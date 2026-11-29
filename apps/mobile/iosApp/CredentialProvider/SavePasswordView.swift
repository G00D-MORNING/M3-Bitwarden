import Shared
import SwiftUI

/// "Save to M3 Bitwarden?" after a sign-up or password change (iOS 26.2+ save requests).
/// Shows what will happen (new login, new password for an existing one, or the site added to an
/// existing login) and uploads before iOS closes the sheet.
struct SavePasswordView: View {
    let plan: ProviderSave
    let onSave: () async -> String?
    let onCancel: () -> Void

    @State private var saving = false
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                HStack {
                    Spacer()
                    GlassCloseButton { onCancel() }
                }
                M3Emblem(symbol: symbol, size: 128, busy: saving)
                VStack(spacing: 8) {
                    Text(title).font(.system(size: 28, weight: .bold)).multilineTextAlignment(.center)
                    Text(subtitle).font(.body).foregroundStyle(M3.onSurfaceVariant).multilineTextAlignment(.center)
                }
                VStack(spacing: 2) {
                    row("Website", plan.domain, symbol: "globe", top: true, bottom: plan.username.isEmpty)
                    if !plan.username.isEmpty {
                        row("Benutzername", plan.username, symbol: "person.fill", top: false, bottom: true)
                    }
                }
                if let error { M3Error(text: error) }
                VStack(spacing: 12) {
                    Button {
                        Task {
                            saving = true
                            error = await onSave()
                            saving = false
                        }
                    } label: {
                        HStack {
                            if saving { ProgressView().tint(M3.onPrimary) } else { Image(systemName: "checkmark"); Text(action) }
                        }
                    }
                    .buttonStyle(M3ButtonStyle())
                    .disabled(saving)
                    Button("Nicht jetzt") { onCancel() }
                        .buttonStyle(M3ButtonStyle(kind: .text, height: 48))
                        .disabled(saving)
                }
            }
            .padding(24)
        }
        .background(M3.surfaceContainer.ignoresSafeArea())
    }

    private var symbol: String {
        switch plan.kind {
        case "update": "key.horizontal.fill"
        case "link": "link"
        default: "square.and.arrow.down.fill"
        }
    }

    private var title: String {
        switch plan.kind {
        case "update": "Passwort aktualisieren?"
        case "link": "Website hinzufügen?"
        default: "Login speichern?"
        }
    }

    private var subtitle: String {
        switch plan.kind {
        case "update": "Das neue Passwort ersetzt das alte in „\(plan.itemName)“."
        case "link": "Diese Zugangsdaten gibt es schon in „\(plan.itemName)“. M3 Bitwarden merkt sich, dass sie auch hier gelten."
        default: "Neuer Login „\(plan.itemName)“ in M3 Bitwarden."
        }
    }

    private var action: String {
        switch plan.kind {
        case "update": "Aktualisieren"
        case "link": "Hinzufügen"
        default: "Speichern"
        }
    }

    private func row(_ label: String, _ value: String, symbol: String, top: Bool, bottom: Bool) -> some View {
        HStack(spacing: 16) {
            Image(systemName: symbol)
                .frame(width: 40, height: 40)
                .background(Circle().fill(M3.secondaryContainer))
                .foregroundStyle(M3.onSecondaryContainer)
            VStack(alignment: .leading, spacing: 2) {
                Text(label).font(.caption).foregroundStyle(M3.onSurfaceVariant)
                Text(value).font(.body).foregroundStyle(M3.onSurface).lineLimit(1).truncationMode(.middle)
            }
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(
            UnevenRoundedRectangle(topLeadingRadius: top ? 20 : 4, bottomLeadingRadius: bottom ? 20 : 4, bottomTrailingRadius: bottom ? 20 : 4, topTrailingRadius: top ? 20 : 4)
                .fill(M3.surface)
        )
    }
}
