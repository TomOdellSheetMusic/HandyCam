# Release candidate checks

Record the app version, OBS and Droidcam plugin versions, device model, Android
version, connection type, and result for each run. Test the signed release APK,
including an upgrade from the previous published build.

- Connect and reconnect over Wi-Fi and USB; verify discovery and manual connection.
- Exercise camera and screen capture, MJPEG and AVC, audio and video, and available lenses.
- Check controls, preview, orientation, frame rate and resolution changes.
- Tap each port once. Verify the number is selected and the numeric keyboard opens
  without covering the field. Save with Done or the checkmark. Check that invalid
  and duplicate ports are rejected and each running service locks its own port.
- Scroll both tabs and verify the streaming controls stay above the bottom tabs.
  Start a camera stream and check that Preview and Stop Streaming are accessible
  from either tab. Check that Back from Settings restores the Stream form and
  scroll position without interrupting video.
- Change Fill screen and Framing grid in Settings and in Preview. Verify both
  screens agree after restarting the app and the outgoing video is unchanged.
- Try each grid size. Disable each preview gesture separately and verify a pinch
  never triggers focus or exposure changes when one finger lifts.
- Switch between System, Light and Dark. Check navigation icon contrast and
  scrolling behind the floating buttons. Verify the last setting is reachable.
- With Keep screen awake on, leave Preview untouched past a short screen timeout.
  Verify the screen stays awake. While streaming, check that normal timeout resumes
  after returning to Stream and after pressing Home from Preview. Turn Keep screen
  awake off and verify normal timeout also applies in Preview.
- In both AVC and MJPEG, select a white balance preset, lower exposure and zoom in.
  Lock and unlock the phone, then leave Preview and reopen it from the main menu.
  After each step, verify the feed matches the displayed settings before touching
  any controls or tapping to focus.
- Stream with the screen off and app in the background, including an extended session;
  check audio/video synchronization, heat, and recovery after network interruptions.
- Deny permissions, occupy the stream port, interrupt screen sharing, and confirm
  the app reports failure and releases the microphone, camera, and notification.
- Test on multiple Android versions and manufacturers, including the minimum supported
  version and current Android; record unsupported combinations and known issues.
- Verify release signing, version code, upgrade, APK installation and release notes.

The stream and web control server currently have no authentication or encryption.
Test only on trusted networks and include this limitation in release notes.
