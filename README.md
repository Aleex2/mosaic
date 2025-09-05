# Mosaic - Multimedia Gallery App

Mosaic is an Android application that allows users to **upload, view, and manage multimedia files** (images, videos, and audio) in a collaborative environment. The app provides an intuitive interface, inspired by the look of a real photo album, with cards that can be flipped to reveal file descriptions.

##  Features

- **Upload & Share**: Add images, videos, and audio files to a shared gallery using Firebase Storage.
- **Collaborative Workspace**: Multiple users can upload and view files in the same shared gallery.
- **Multimedia Playback**:
  - View images with Glide
  - Watch videos with ExoPlayer
  - Play audio files with MediaPlayer
- **Interactive UI**:
  - Flip-card animation (using EasyFlipView) to view file descriptions on the back of each card
  - Play, pause, seek, and control video/audio playback
- **Organize Content**: Add custom titles or captions for uploaded files.
- **Modern UI/UX**: Designed with XML layouts, `RecyclerView`, and `CardView` for a clean and familiar experience.

##  Tech Stack

- **Language**: Java
- **IDE**: Android Studio
- **UI**: XML layouts, RecyclerView, CardView, FloatingActionButton
- **Firebase**:
  - Realtime Database (store file metadata, sync across devices)
  - Storage (upload/download images, videos, and audio files)
- **Libraries**:
  - [Glide](https://github.com/bumptech/glide) – image loading
  - [ExoPlayer](https://github.com/google/ExoPlayer) – video playback
  - [EasyFlipView](https://github.com/wajahatkarim3/EasyFlipView) – flip-card animations

##  Usage

- Launch the app and navigate to the main gallery.
- Use the **“+” Floating Action Button** to upload new files.
- Add a description before uploading to personalize your files.
- Interact with uploaded content:
  - Tap to play/pause audio or video.
  - Swipe/seek through media.
  - Tap the top of a card to flip it and see the description.

##  Use Cases

- Personal multimedia album
- Shared memory collection with friends
- Educational flashcards (text on the back of cards)
- Collaborative project galleries

