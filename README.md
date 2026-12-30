# NKS MUSIC — Android starter project

A Spotify-inspired dark Android music player starter with:
- Offline playback of audio files selected from the device (Android document picker)
- Online playback from a direct HTTP(S) audio URL (for example, an MP3 URL)
- Play/pause, next and previous controls
- Custom green N logo and dark interface

## Build APK
1. Install Android Studio on a computer and open this folder as a project.
2. Allow Gradle sync to finish. Internet is required to download Android Gradle Plugin and Media3 dependencies.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.
5. Transfer it to your Android phone and install it. If prompted, allow installation from that source.

## Important limitations
- This is a starter player, not a complete Spotify clone.
- Online playback requires a direct audio URL. It does not search YouTube, extract YouTube audio, or bypass streaming-service restrictions.
- Background playback / media notification, playlists saved across launches, album-art fetching, lyrics, equalizer and production signing are not yet implemented.
- The project needs Android Studio/Gradle to compile; an APK is not prebuilt in this ZIP.
