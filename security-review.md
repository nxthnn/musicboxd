# Security and Privacy Review

## Data Privacy and Permissions

Musicboxd requests only the INTERNET permission, following the principle of least privilege. It does not access location, contacts, external storage, cameras or microphones.

The diary stores album information, ratings, optional notes and timestamps. No user accounts are required. Search queries are sent to MusicBrainz, while album identifiers are used by the Cover Art Archive. These services may receive IP addresses and request metadata. Diary entries are never uploaded.

## Storage and Transmission Security

Network requests use HTTPS, protecting data in transit. Room stores diary entries within private application storage, while parameterised queries mitigate SQL injection risks.

Cloud backups are disabled using android:allowBackup="false", although device-to-device transfers may remain possible on some devices.

The database lacks application-level encryption, creating an exposure risk on rooted devices or through debugging access. Encryption was deferred to prioritise core functionality within the coursework timescale.

## Compliance Assessment and Remediation

| Guideline | Status | Findings |
|---|---|---|
| Least privilege | Met | INTERNET permission only |
| Secure transmission | Met | HTTPS requests |
| Backup protection | Partial | Cloud backups disabled; device transfers require verification |
| Database encryption | Gap | No application-level encryption |
| Input validation | Partial | Notes have no maximum length |
| Cleartext protection | Partial | No explicit network security configuration |
| Developer privacy | Gap | Developer email exposed in User-Agent |
| Privacy transparency | Gap | No user-facing privacy notice |

### Production Remediation

- Encrypt the diary using SQLCipher, protecting its passphrase with Android Keystore.
- Explicitly block cleartext traffic through network security configuration.
- Configure and test backup exclusion rules.
- Enforce a 500-character note limit in the UI and ViewModel.
- Replace the developer email with a dedicated project contact address.
- Provide a privacy notice explaining external API requests and local data storage.

Local storage reduces unnecessary disclosure but limits recovery following device loss. Production development should balance confidentiality, usability and recoverability.

## References

- [Android Privacy and Security](https://developer.android.com/privacy-and-security)
- [Network Security Configuration](https://developer.android.com/privacy-and-security/security-config)
- [Backup Security](https://developer.android.com/privacy-and-security/risks/backup-best-practices)
- [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
- [SQLCipher](https://www.zetetic.net/sqlcipher/)