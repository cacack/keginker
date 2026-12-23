# NFC e-paper display catalog

What published sources say about NFC e-paper displays, and how **Report a
display** recognizes each. Compiled 2026-12-23 from source code and
documentation; only the displays that [protocols.md](protocols.md) calls
verified have been read or written with KegInker. A chip maker or an NFC type
alone never identifies a product.

## Written over NFC

| Displays | How they identify themselves | In Report a display |
|---|---|---|
| Waveshare classic | NFC-A, UID `WSDZ10m` in ASCII; Proxmark3 lists `FSTN10m` and `FSTN11m` for the 1.54" B | `WSDZ10m` recognized |
| Waveshare Rev2.2 | ISO-DEP, historical bytes start `YZRCOS` | recognized |
| EZ Sign and Santek | ISO-DEP, answers `00 D1` | decoded |
| Good Display FM1280 modules, Tapmora | ISO-DEP, answers `00 D1`; the six-color Tapmora adds an `E0` color table ([inkytap][inkytap]) | reply shown; six-color panels aren't decoded |
| VidaBay Snap | ISO-DEP, UID starts `1D`, answers `00 4A` ([inkframe][inkframe], [MagPaper][magpaper]) | decoded |
| SpaceInk and DeerPhoneCase phone cases | NFC-A Type 2, UID starts `1D`; describes itself only after a login and a mode switch ([inkwell][inkwell]) | chip maker only |
| TNEPD 1.54" hang tags (LaiTuShow app) | NFC-A, answers `BC B1` in its own framing ([InkTag][inktag]) | standard reads only |
| Seeed WorkCard | NFC-V, ST M24LR chip ([NFC_ePaper][seeed]) | standard reads only |
| INKZONE 3.7" cases and badges | answer `D0 D1 03 00 01` ([friends_badge][friends]) | standard reads only |

## Battery-powered shelf labels

Their NFC record identifies the label; the maker updates the image by radio.

| Label | How it identifies itself | In Report a display |
|---|---|---|
| Hanshow (Nowa, Nebular, Nebular Pro, Stellar) | The Nowa is Type 4, with a known capability container and a text record of four hex bytes ([nowa154-etag][nowa]). Some Nebular Pro sizes are reported with a Type 2 chip ([badge437][badge437]) | named when the container and record both match |
| SES-imagotag (Vusion) | Type 2, link to `nfc.imagotag.com` ([OpenVusion][openvusion]) | named |
| XTE | Type 2, text of Bluetooth address, type, size and colors ([xte-esl][xte]) | named |
| Pricer | Link ending in a 10-character ID ([TagTinker][tagtinker]) | link shown |
| SoluM | NXP chip on some sizes ([OpenEPaperLink][solum]); record not found | standard reads only |
| Minew, Waveshare ESL, Zhsunyco, Opticon | Makers mention NFC; no published read found | standard reads only |
| Gicisky, Displaydata | Nothing published about NFC found | standard reads only |

A label with an empty battery may not answer over NFC at all, as the Nowa
doesn't.

## Commands KegInker doesn't send

A vendor command joins the probe when its sources agree that it only reads
and it needs no login.

| Command | Why it's held |
|---|---|
| `F0 D8 00 00 05 …` | [nfcink][nfcink] calls it a read of user data; [alt-core][altcore] calls it a panel type setting. Good Display's FM1280 manual should settle it. |
| `BC B1` (TNEPD) | One source, checked against a simulator. |
| `D0 D1 03 00 01` (INKZONE) | Shares its opcode with image writes, and differs in one byte from the command that ends one. |
| `B0`, `B1`, `AF E0 01 91` (phone cases) | A login, then a mode switch. |
| `00 20 …` (PIN) and other logins | Failed tries can lock a chip. |
| `74 B1 …`, `CD …` (Waveshare) | An unlock and setup commands; the tag is already recognized without them. |

[altcore]: https://github.com/alt-core/nfc-eink/blob/682519f87aa6e422930d0f7a178eaa2d0d9640da/src/nfc_eink/protocol.py
[badge437]: https://github.com/steanlab/badge437/blob/main/docs/HARDWARE.md
[friends]: https://github.com/flutter-and-friends/friends_badge/tree/9680dd30d406e3e602d49a41d2ced6b0eb541fbf/lib/src
[inkframe]: https://github.com/Zamua/inkframe/blob/773bc2079d12c63d46c22a13c1e3ddba7c53a28e/docs/protocol.md
[inktag]: https://github.com/SeanChangX/InkTag/tree/6db5ebb22c7d43f82619bb6d05bed2a578ebd051/app/src/main/java/app/inktag/driver/core
[inkwell]: https://github.com/visiuun/inkwell/blob/042dbef7e51b9e8f3e43a714d3fd871b7c2b0878/README.md
[inkytap]: https://github.com/donny/inkytap/blob/8db7d16f0923b32d12d0df6c509f38090ee5a542/docs/nfc-protocol-notes.md
[magpaper]: https://github.com/greg100795/MagPaper/blob/96558df67ad0cb642a02e5ee41eddc16d8b5cc05/PROTOCOL.md
[nfcink]: https://github.com/CompassSecurity/nfcink/blob/d606330bf98ac7e514a8bd85005dee9b4ee9b868/nfcink/protocol.py
[nowa]: https://github.com/wang551/nowa154-etag/tree/fb549cac92268883f80976381f7613c5ca55a349/docs
[openvusion]: https://github.com/H0nz4k/OpenVusion/blob/e23a891ffa09917e5c42f4943beab4243315533f/tools/ElaTool/README.md
[seeed]: https://github.com/Seeed-Studio/NFC_ePaper/tree/adf59db0fd88a3d7556b66d944aa21e340ce5950/WorkCard
[solum]: https://github.com/OpenEPaperLink/OpenEPaperLink/wiki/NFC-Solum-2.9%E2%80%B3-and-1.54%E2%80%B3
[tagtinker]: https://github.com/i12bp8/TagTinker/blob/main/nfc/tagtinker_nfc.c
[xte]: https://github.com/mattjoyce/xte-esl/blob/24d8fd0d41f3ea734b49c6d8df4b86ff8236dfaa/docs/nfc-findings.md
