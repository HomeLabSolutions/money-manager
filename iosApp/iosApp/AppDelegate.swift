import FirebaseAuth
import FirebaseCore
import GoogleSignIn
import MoneyManagerShared
import UIKit

@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        if Bundle.main.url(forResource: "GoogleService-Info", withExtension: "plist") != nil {
            FirebaseApp.configure()
        }
        return true
    }
}

final class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?
    private var authListener: AuthStateDidChangeListenerHandle?

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options: UIScene.ConnectionOptions) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let window = UIWindow(windowScene: windowScene)
        self.window = window

        if FirebaseApp.app() != nil {
            let auth = Auth.auth()
            let actions = FirebaseSignInActions(window: window)
            displaySession(auth.currentUser, actions: actions)
            authListener = auth.addStateDidChangeListener { [weak self] _, user in
                self?.displaySession(user, actions: actions)
            }
            handleAuthCallbacks(options.urlContexts)
        } else {
            window.rootViewController = MainViewControllerKt.firebaseConfigurationViewController()
        }
        window.makeKeyAndVisible()
    }

    func scene(_ scene: UIScene, openURLContexts contexts: Set<UIOpenURLContext>) {
        handleAuthCallbacks(contexts)
    }

    func sceneDidDisconnect(_ scene: UIScene) {
        if let authListener {
            Auth.auth().removeStateDidChangeListener(authListener)
            self.authListener = nil
        }
    }

    private func handleAuthCallbacks(_ contexts: Set<UIOpenURLContext>) {
        guard FirebaseApp.app() != nil else { return }
        for context in contexts {
            if !GIDSignIn.sharedInstance.handle(context.url) {
                _ = Auth.auth().canHandle(context.url)
            }
        }
    }

    private func displaySession(_ user: User?, actions: FirebaseSignInActions) {
        if user == nil {
            window?.rootViewController = MainViewControllerKt.mainViewController(actions: actions)
        } else {
            window?.rootViewController = MainViewControllerKt.signedInViewController { [weak self] in
                self?.signOut()
            }
        }
    }

    private func signOut() {
        do {
            try Auth.auth().signOut()
            GIDSignIn.sharedInstance.signOut()
        } catch {
            let alert = UIAlertController(
                title: "Could not sign out",
                message: error.localizedDescription,
                preferredStyle: .alert
            )
            alert.addAction(UIAlertAction(title: "OK", style: .default))
            window?.rootViewController?.present(alert, animated: true)
        }
    }
}
