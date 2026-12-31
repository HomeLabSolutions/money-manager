import FirebaseAuth
import FirebaseCore
import GoogleSignIn
import MoneyManagerShared
import UIKit

final class FirebaseSignInActions: NSObject, SignInActions {
    private weak var window: UIWindow?
    private var verificationID: String?

    init(window: UIWindow) {
        self.window = window
    }

    func signInWithGoogle(completion: @escaping (String?) -> Void) {
        guard let clientID = FirebaseApp.app()?.options.clientID,
              let controller = window?.rootViewController else {
            completion("Google Sign-In is unavailable. Check the Firebase configuration.")
            return
        }

        GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientID)
        GIDSignIn.sharedInstance.signIn(withPresenting: controller) { result, error in
            guard let user = result?.user, let idToken = user.idToken?.tokenString else {
                completion(error?.localizedDescription ?? "Could not complete Google Sign-In.")
                return
            }

            let credential = GoogleAuthProvider.credential(
                withIDToken: idToken,
                accessToken: user.accessToken.tokenString
            )
            Auth.auth().signIn(with: credential) { _, error in
                completion(error?.localizedDescription)
            }
        }
    }

    func signInWithEmail(email: String, password: String, completion: @escaping (String?) -> Void) {
        Auth.auth().signIn(withEmail: email, password: password) { _, error in
            completion(error?.localizedDescription)
        }
    }

    func sendSmsCode(phoneNumber: String, completion: @escaping (String?) -> Void) {
        verificationID = nil
        PhoneAuthProvider.provider().verifyPhoneNumber(phoneNumber, uiDelegate: nil) { [weak self] id, error in
            guard let id else {
                completion(error?.localizedDescription ?? "Could not send a verification code.")
                return
            }

            self?.verificationID = id
            completion(nil)
        }
    }

    func verifySmsCode(code: String, completion: @escaping (String?) -> Void) {
        guard let verificationID else {
            completion("Request a new verification code.")
            return
        }

        let credential = PhoneAuthProvider.provider().credential(
            withVerificationID: verificationID,
            verificationCode: code
        )
        Auth.auth().signIn(with: credential) { _, error in
            if error == nil {
                self.verificationID = nil
            }
            completion(error?.localizedDescription)
        }
    }
}
