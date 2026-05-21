import SwiftUI
import FirebaseCore
import ComposeApp

@main
struct iosAppApp: App {
    init() {
        FirebaseApp.configure()
        IosKoinKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .ignoresSafeArea(.keyboard)
        }
    }
}
