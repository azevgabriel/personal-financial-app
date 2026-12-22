# Personal Financial App

An Android app, written in Kotlin, to keep track of personal money.

What it does today:

- Add, edit and delete accounts: checking, savings, cash, credit card and investment.
- Show the balance of each account and the total for each currency.
- Mark a balance as money owed, so it is subtracted from the total.

Everything is stored on the phone, and the app doesn't ask for network access. Android's own
backup can include the data if it is turned on for the phone.

## Build and run

Open the folder in Android Studio and press Run, or from a terminal with the Android SDK installed:

```sh
./gradlew installDebug              # install on a connected phone or emulator (Android 8.0 or newer)
./gradlew test lintDebug            # tests and lint
```

## Layout

- `core`: accounts and money rules in plain Kotlin, with no Android code.
- `app`: the Android app, with Jetpack Compose screens and a Room database.

Amounts are stored as whole numbers in the smallest unit of the currency (cents), never as decimals.
