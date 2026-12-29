import UIKit

@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        return true
    }

    func application(_ application: UIApplication, configurationForConnecting connectingSceneSession: UISceneSession, options: UIScene.ConnectionOptions) -> UISceneConfiguration {
        let config = UISceneConfiguration(name: "Default Configuration", sessionRole: connectingSceneSession.role)
        config.delegateClass = SceneDelegate.self
        return config
    }
}

final class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options connectionOptions: UIScene.ConnectionOptions) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let w = UIWindow(windowScene: windowScene)
        w.backgroundColor = SLXColor.bgPage
        window = w
        SLXRoot.window = w
        if SLXSession.isLoggedIn {
            w.rootViewController = SLXRoot.mainController()
        } else {
            w.rootViewController = UINavigationController(rootViewController: LoginViewController())
        }
        w.makeKeyAndVisible()
    }
}

enum SLXRoot {
    static weak var window: UIWindow?

    @MainActor
    static func mainController() -> UIViewController {
        return MainTabBarController()
    }

    @MainActor
    static func showMain() {
        guard let window = window else { return }
        let root = mainController()
        UIView.transition(with: window, duration: 0.25, options: .transitionCrossDissolve, animations: {
            window.rootViewController = root
        })
    }

    @MainActor
    static func showLogin() {
        guard let window = window else { return }
        let root = UINavigationController(rootViewController: LoginViewController())
        UIView.transition(with: window, duration: 0.25, options: .transitionCrossDissolve, animations: {
            window.rootViewController = root
        })
    }
}
