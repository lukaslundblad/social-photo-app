# Photo-Sharing Social App (Android + Flask)

A small Instagram-style social app with an **Android client (Java)** and a **REST backend (Python/Flask)**.
Users can sign up, post photos with a caption and location, follow friends, see a feed of their friends' posts,
and like and comment on posts.

*Built as a two-person project in the course TDDD80 – Mobile and Social Applications at Linköping University
(1st year, spring 2024).*

## Features

- **Accounts:** registration and login, passwords hashed with **bcrypt**, **JWT** access tokens, and logout
  with server-side token revocation (a blocklist stored in the database)
- **Posts:** photo upload from the app (Base64-encoded), caption and geotagged location
- **Feed:** shows only posts from people you follow, newest first
- **Social:** follow/unfollow, likes (toggle), and comments with timestamps
- **Deployment-ready config:** uses SQLite locally and switches to **PostgreSQL** automatically when an Azure
  connection string is present

## Architecture

```
Android app (Java)                       Flask backend (Python)
  Fragments + Navigation component  ──►   REST API (server.py)
  Volley HTTP requests, Gson         JSON   SQLAlchemy models (database.py)
  Location services                  ◄──   SQLite (local) / PostgreSQL (Azure)
```

**Data model:** `User`, `Content` (posts) and `Comment`, plus many-to-many tables for `Friends` (a
self-referencing relationship on `User`), `LikedBy` and `TaggedUsers`. There's also an `InactiveTokens` table for
revoked JWTs.

## My contribution

I mainly worked on the **backend**: the database model and relationships (friends, likes, comments), the API
endpoints for the social features and the friends-only feed, and the pytest test suite in
[`BackEnd/testDB.py`](BackEnd/testDB.py). **Arthur** mainly built the **Android app**. We designed the API
between the two together.

We also ran a usability test with five test users. The report (in Swedish) is in
[`docs/usability-report-sv.pdf`](docs/usability-report-sv.pdf).

## Running it

**Backend** (Python 3.10+):

```bash
cd BackEnd
python -m venv venv
source venv/bin/activate        # Windows: venv\Scripts\activate
pip install -r requirements.txt
export JWT_SECRET_KEY=something-secret   # optional for local testing
python server.py                # serves on http://127.0.0.1:5000
```

The tests expect the server to be running: `pytest testDB.py`.

**Android app:** open `FrontEnd/` in Android Studio (2023 or newer) and run it on an emulator. The app talks to
`http://10.0.2.2:5000`, which is the emulator's address for your computer's localhost.

## What I'd do differently today

This was a first-year project. Looking back, these are the main things I'd improve:

- **Authorisation:** several endpoints (likes, follows, comments) take user IDs from the URL or body instead of
  reading the user from the JWT, so one user could act as another. Every write endpoint should require a token and
  use `get_jwt_identity()`.
- **Error handling:** `GET /user/<name>` returns a plain string when the user doesn't exist. The app expects JSON,
  so it crashes. This was the top issue in our usability test, and the fix is to always return JSON with a status
  field.
- **Images** are stored as Base64 strings in the database. Object storage plus a URL would scale much better.
- **Tests** run against a live server. Using Flask's test client with a throwaway database throughout would make
  them self-contained.
