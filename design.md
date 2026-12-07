# Musicboxd: App Description and Design

## App Overview

**Developer:** Nathan Morgan (2508007)  
**App Title:** Musicboxd

### Core Functionalities

- Search albums using the MusicBrainz database.
- View album artwork and tracklists.
- Log listens with a 1–5 star rating and optional note.
- Review, edit ratings and delete diary entries.
- Access saved diary entries offline.
- Retain UI state during rotation and recover from network errors.

### Module Requirements

- **MUST:** Interactive Compose UI and configuration-change state retention.
- **SHOULD:** LazyColumn lists, MVVM, StateFlow, multi-screen navigation, API integration and error handling.
- **COULD:** Room persistence and independently researched networking features, including debouncing, rate limiting and automated retries.

## UI/UX Design and View Layer

### Orientation and Screenshots

The app uses a dark Material 3 theme with green accents. Portrait and landscape share a responsive single-column layout. Landscape remains usable but is not optimised; a two-pane layout is future work.

Screenshots are available in the [App-screenshots](App-screenshots/) folder.

### Compose UI Structure

- **SearchScreen:** Search field, AlbumCards, loading indicator, error feedback and empty states.
- **AlbumDetailScreen:** Artwork, album metadata, LogListenSection and TrackRows.
- **DiaryScreen:** DiaryItems displaying artwork, ratings, notes and deletion controls.

### State Hoisting and Responsive Design

AlbumCard, TrackRow, LogListenSection and DiaryItem are stateless, receiving data and callbacks through parameters. Screen state is hoisted into ViewModels.

Column, LazyColumn and fillMaxWidth adapt layouts to available width. Artwork uses fixed sizes of 64dp in lists and 200dp on the detail screen.

## MVVM Architecture and State Management

### ViewModels

- **SearchViewModel:** Query, loading, results, search completion and errors.
- **AlbumDetailViewModel:** Album, loading, errors, selected rating, note, saving status and feedback.
- **DiaryViewModel:** Diary entries observed from Room.

ViewModels expose read-only StateFlow and survive configuration changes.

### Unidirectional Data Flow

SearchScreen forwards user input through onQueryChange. SearchViewModel updates the query, applies a 500ms debounce and invokes MusicRepository.searchAlbums. The repository maps API responses into AlbumSummary models.

User events flow up through callbacks, while updated state flows down through StateFlow, triggering UI recomposition.

### Model and Data Layer

MusicBrainzApi uses Retrofit and DTOs for remote data. MusicRepository maps responses into application models. DiaryRepository mediates access to the Room DAO, keeping persistence logic separate from the UI.

### Schemas

**Room – diary_entries:**

- id: auto-generated primary key
- albumId, albumTitle, artist
- rating: integer (1–5)
- note: optional text
- loggedAt: epoch milliseconds

**MusicBrainz JSON:**

- Release-group search: id, title, primary-type, first-release-date, artist-credit.
- Release lookup: media containing tracks with position, title and length.

## Navigation and Resilience

Navigation Compose uses three routes: search (start), album/{albumId}, and diary.

The album identifier is passed through a string route argument and retrieved from the back stack entry. Back navigation uses popBackStack.

Repositories return Result objects. Network failures display feedback and Retry. HTTP 503 responses trigger retries after 1.5 and 3 seconds. Requests are limited to one per 1.1 seconds. Database write failures produce user-facing feedback.