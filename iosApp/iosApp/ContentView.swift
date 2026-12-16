import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Self.Context) -> UIViewController {
        FoldAwareViewController(content: MainViewControllerKt.MainViewController())
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}

/// Hosts the Compose view controller and reports the fold posture to Kotlin.
///
/// Compose Multiplatform does not fill `windowPosture` on iOS, so we read the hinge ourselves
/// (iOS 27.1+, e.g. iPhone Duo): `UIHingeInteraction` tells whether the device is half open,
/// and the `.division` reserved region tells whether the fold is vertical (book) or
/// horizontal (tabletop). The result goes to `IosFoldBridge`.
final class FoldAwareViewController: UIViewController {
    private let content: UIViewController
    private var isHalfOpened = false
    private var lastReport: (Bool, Double, Double)?

    init(content: UIViewController) {
        self.content = content
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()

        addChild(content)
        content.view.frame = view.bounds
        content.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(content.view)
        content.didMove(toParent: self)

        #if HAS_HINGE_API
        if #available(iOS 27.1, *) {
            let interaction = UIHingeInteraction { [weak self] _, update in
                guard let self else { return }
                if let hinge = update.hinge {
                    self.isHalfOpened = hinge.status == .partiallyOpen
                    NSLog("%@", "[Fold] hinge status=\(hinge.status) angle=\(hinge.angle * 180 / .pi)°")
                } else {
                    self.isHalfOpened = false
                    NSLog("%@", "[Fold] no hinge available")
                }
                self.recomputeSoon()
            }
            view.addInteraction(interaction)
        }
        #else
        NSLog("%@", "[Fold] built without hinge SDK – fold detection disabled")
        #endif
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        recompute()
    }

    override func viewWillTransition(to size: CGSize, with coordinator: UIViewControllerTransitionCoordinator) {
        super.viewWillTransition(to: size, with: coordinator)
        coordinator.animate(alongsideTransition: nil) { [weak self] _ in self?.recomputeSoon() }
    }

    /// Reserved regions can still be empty right after a hinge callback and fill in shortly after
    /// without any event, so read them now and a few more times over ~0.75 s.
    private func recomputeSoon() {
        recompute()
        for delay in [0.1, 0.3, 0.75] {
            DispatchQueue.main.asyncAfter(deadline: .now() + delay) { [weak self] in self?.recompute() }
        }
    }

    private func recompute() {
        var foldWidth = 0.0
        var foldHeight = 0.0
        #if HAS_HINGE_API
        if #available(iOS 27.1, *) {
            if let fold = view.reservedRegions(kind: .division, options: .includeInactive).first {
                foldWidth = Double(fold.frame.width)
                foldHeight = Double(fold.frame.height)
            }
        }
        #endif

        let report = (isHalfOpened, foldWidth, foldHeight)
        if let last = lastReport, last == report { return }
        lastReport = report
        NSLog("%@", "[Fold] halfOpened=\(isHalfOpened) fold=\(foldWidth)x\(foldHeight)")
        IosFoldBridge.shared.update(isHalfOpened: isHalfOpened, foldWidth: foldWidth, foldHeight: foldHeight)
    }
}
