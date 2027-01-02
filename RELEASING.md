# Releasing Time Until

The standalone repository owns its build and releases. Run **Android Release** under Actions, selecting the main branch. The same workflow can later be dispatched by an authorized private release controller.

| Mode | Result |
| --- | --- |
| build (default) | Unsigned APK artifact, no key or release required |
| sign | Signed and verified APK plus SHA256SUMS.txt as an artifact |
| publish | Signed APK and checksum published to a new v-prefixed GitHub release |

Enter the exact versionName for publish (without the v prefix). Increment versionName and versionCode in Gradle before a new release. Existing tags are never overwritten by the workflow. A successful artifact is not physical-device test evidence; run sign first and test the signed APK before publishing.

## Signing setup

In this repository's Settings → Secrets and variables → Actions, configure:

- Secret `ANDROID_KEYSTORE_BASE64`: base64 of your release keystore file.
- Secret `ANDROID_KEYSTORE_PASSWORD`: store password.
- Secret `ANDROID_KEY_ALIAS`: key alias.
- Secret `ANDROID_KEY_PASSWORD`: private key password.
- Variable `ANDROID_CERT_SHA256`: SHA-256 fingerprint of the intended signing certificate from your trusted local keystore (colons are accepted).

Use the existing release key if you require in-place updates of previously installed versions. A newly generated, unrelated signing key normally requires uninstalling the previous app, which may erase app data; export or back up data first. Keep an encrypted offline backup of the chosen signing key and passwords. Never commit or send signing credentials in chat. The build job receives no signing secrets. The signing job verifies the expected certificate and removes its temporary keystore; the publish job receives only the signed artifact and its checksum.

The signed artifact is named `TimeUntil-v<version>.apk`. Releases and checksums are published in this repository; consumers can fetch public metadata without a privileged token.
