# Security

## What to expect

Programs run with the rights of the Android app that hosts them, and nothing more: Android's own sandbox is the boundary.
Inside it, LocalRun does not enforce Windows' boundaries. File permissions, restricted tokens and app containers are kept but
not checked, and a browser's sandbox protects less than on Windows. If you give the app access to all files, every
Windows program has it. Do not use LocalRun to open what you do not trust.

## What the app does on the network

- It downloads Windows from Microsoft's server, over plain HTTP as that server offers it, and checks its SHA-256 before it is used.
- *Get programs* downloads from the makers' own sites over HTTPS and checks each file's SHA-256. Google Chrome is the exception:
  it is always the newest version, so there is no SHA-256 to check it against.
- Once a day it asks GitHub whether there is a newer version. *Help and feedback* → *Check for a new version* turns that off.
- There is no account, no advertising and no measuring of use. A report is only sent if you send it.

Everything else on the network is done by the Windows programs that you start.

## Reporting

Please report privately, with *Report a vulnerability* on the repository's
[Security page](https://github.com/localrunpocket/localrun-pocket/security), or by mail to contact@localrun.io, not in a public issue. Of interest are above all:

- ways for a Windows program to get more than the app has;
- ways for another Android app to run programs in LocalRun or to read its files without the user;
- ways around the check of the downloaded Windows image.

That LocalRun does not enforce a boundary listed above is known. Only the latest version gets fixes.
