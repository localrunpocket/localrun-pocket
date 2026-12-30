<p align="center"><img src="docs/images/icon.svg" width="112" height="112" alt="The LocalRun Pocket icon: a P of glass with a play triangle in it"></p>

<h1 align="center">LocalRun Pocket</h1>

<p align="center"><b>Windows programs on your Android phone, on a glass desktop.</b><br>
No root, no cloud, no computer. Based on <a href="https://github.com/everettjf/PocketNT">PocketNT</a>.</p>

<p align="center"><a href="https://github.com/localrunpocket/localrun-pocket/releases/latest">Download</a> · <a href="https://localrun.io">localrun.io</a> · <a href="docs/use.md">How to use it</a> · <a href="https://buymeacoffee.com/localrun">Buy me a coffee</a> · <a href="README.id.md">Bahasa Indonesia</a></p>

![The Start menu of LocalRun Pocket on a phone](docs/images/start.jpg)

LocalRun Pocket runs unmodified `.exe` programs on an arm64 Android phone. ARM64 programs run directly on the phone's processor; x64 and 32-bit
ones go through the translator that Windows 11 for Arm brings. There is no virtual machine and no remote computer.

| LibreOffice Writer | Notepad++ |
| --- | --- |
| ![LibreOffice Writer on the desktop](docs/images/writer.jpg) | ![Notepad++ on the desktop](docs/images/notepadpp.jpg) |

## Based on PocketNT

What makes the programs run is **[PocketNT](https://github.com/everettjf/PocketNT)**, a user-mode NT kernel by its authors, under the GPL-3.0. LocalRun Pocket is a
changed version of PocketNT 0.3.1, made in December 2026. It is a project of its own: PocketNT's authors did not make, check or support it, so please
[report problems here](https://github.com/localrunpocket/localrun-pocket/issues/new/choose) and not to them.

What we changed: the glass look, the taskbar in the middle, round caption buttons, Windows' own pointers, less memory for the desktop, quicker connections
where IPv6 does not work, LibreOffice in *Get programs*, and some repairs. The [changelog](CHANGELOG.md) has the list.

## What you need

- An **arm64 phone with Android 10 or later**, and about **14 GB of free space**.
- **6 GB of memory or more; 8 GB is better.** We tried it on a phone with 12 GB, and with less of it made available, not on a smaller phone.
- A **license for Windows 11**. The app contains no Windows files. It downloads Windows from Microsoft's server after you have accepted Microsoft's terms.

## Install

1. Download the APK from the [releases](https://github.com/localrunpocket/localrun-pocket/releases/latest) and open it on the phone.
2. Choose the language of Windows and accept Microsoft's terms.
3. Tap *Download and install*. It is 6.4 GB, so use Wi-Fi. A download that was interrupted goes on where it stopped.

Android may warn about an app that is not from Google Play, and newer versions of Android may ask for more before they install one whose maker Google has not
[verified](https://developer.android.com/developer-verification). Each release has the SHA-256 of its APK, to compare. [Install](docs/install.md) has the details.

## Tried on our phone

An Infinix Note 60 Pro (Snapdragon, Adreno GPU, 12 GB), Android 16, with an English Windows:

| Program | How it goes |
| --- | --- |
| Notepad++ (ARM64) | opens and types |
| LibreOffice 26.2 (ARM64) | opens and types. The first start takes up to a minute, later ones about 5 seconds |
| Microsoft Edge | opens web pages |
| 7-Zip (ARM64) | installs, and unpacks for *Get programs* |
| File Explorer, Command Prompt | open |
| Claude Code (ARM64) | starts, up to the sign-in |

PocketNT's users have tried [many more](docs/programs.md). How far does it get on your phone? [Tell us](https://github.com/localrunpocket/localrun-pocket/issues/new/choose).

## On security

Programs run with the rights of this Android app, and nothing more. Inside, Windows' own boundaries are **not** enforced: a browser's sandbox protects less than on
a real Windows. Do not open what you do not trust, and think twice before you sign in to important accounts in there. [Security](SECURITY.md) says more, also on
what the app does on the network.

## Build it

```bash
git clone https://github.com/localrunpocket/localrun-pocket.git && cd localrun-pocket
./scripts/build_apk.sh
```

[Development](docs/development.md) says what it needs. More: [use](docs/use.md) · [programs](docs/programs.md) · [architecture](docs/architecture.md) ·
[roadmap and known limits](docs/roadmap.md) · [contributing](CONTRIBUTING.md)

## Support the project

LocalRun Pocket is free. If it is useful to you, you can [buy me a coffee](https://buymeacoffee.com/localrun). That supports LocalRun Pocket, not PocketNT or its authors.

## Contact

contact@localrun.io. For problems with the app an [issue](https://github.com/localrunpocket/localrun-pocket/issues/new/choose) is better, since others can find it.

## License

[GPL-3.0](LICENSE), with PocketNT's [additional terms](ADDITIONAL-TERMS.md) on its name and icon. No warranty.

LocalRun Pocket is not connected with Microsoft or Google. Windows and Microsoft Edge are trademarks of Microsoft, Android is one of Google; other names belong to their owners.
