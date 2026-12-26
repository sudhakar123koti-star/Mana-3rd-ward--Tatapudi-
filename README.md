# Mana 3rd Ward – Tatapudi

Telugu Android starter app for Ward 3, Tatapudi.

## Build APK with GitHub Actions
1. Upload the contents of this folder to the root of your GitHub repository.
2. Open **Actions**.
3. Select **Build Mana 3rd Ward APK** and press **Run workflow**.
4. Open the successful run and download the **Mana-3rd-Ward-APK** artifact.

## Current starter features
- Telugu complaint form
- Complaint ID generation
- Saves submitted complaint on the current phone
- Opens WhatsApp chat to the ward contact number entered by the user in the earlier setup
- Local-only admin complaint list
- Deep-link scheme: `mana3rdward://home`

## Important limitations
This is a starter build, not a production multi-user system. Complaints are saved only on the phone where they are entered. WhatsApp opens with a prepared message and the resident must press Send. Shared admin dashboard, secure admin login, cloud complaint storage, and push notifications require a backend such as Firebase and its project configuration. Do not publish this app as a completed public service until those are implemented and tested.
