<p align="center"><img src="docs/icon.png" width="96" alt="Perang Robot Kotak icon"></p>

# Perang Robot Kotak

A blocky first-person game: walk around a pixel-art block world, blast waves of cartoon robots
(they burst into little cubes) and stack blocks to build cover. Six weapons to switch between. Every wave brings more robots than
the last, with no end, and every 5th wave brings boss robots.
Made to be friendly for young players: easy mode, slow robot shots you can dodge, aim help and hearts that refill.
For older players, HARD mode has robots that work as a team.

![Perang Robot Kotak screenshot](docs/screenshot.png)

*Bahasa Melayu: [lihat di bawah](#bahasa-melayu).*

## Language

The game is in **Bahasa Melayu** and **English**. On the menu, tap **BAHASA MELAYU** or **ENGLISH**; the choice is saved on the
device. A new install starts in Bahasa Melayu. When you play with friends, everyone sees the game messages in their own language.

Made by Muhammad Morris Banyang in Kajang, Selangor, Malaysia.

## Maps

Pick a map on the menu with the arrow buttons (controller: LB / RB, keyboard: M). Every map is 98 x 98 blocks: the town in the
middle has gates on every side, and new outskirts spread all around it. You start at your base on one side; the robots come in from
their bases and entry points all around, and find their way through gates, doors, alleys and tunnels.

| Map | What it is |
|---|---|
| Meadow | rolling hills and woods, a new shape every game; robots come from every side |
| Sand Town | desert town with tunnels, a long middle street, arches, rooftops and painted A and B zones; dunes, old ruins and two oases around it |
| Container Docks | sunset port with stacked shipping containers, a crane and a warehouse; more container yards, two big sheds and the harbour water with piers |
| Snow Fort | stone fort on snowy hills with four gates and corner towers; pine woods, stone huts and four lookout towers to climb, with falling snow |
| Old Village | cobbled streets, tiled roofs, a church bell tower, market stalls and a fountain; farms, barns, orchards and a windmill around it |

## Levels

- **EASY**: slow robots, slow shots, strong aim help. Good for young players.
- **NORMAL**: faster robots and shots.
- **HARD**: robots work as a team. Each one has a job, shown by the light on its antenna: **red** rushes straight at you,
  **green** sneaks round to your side or back, **blue** is a sharpshooter that stays back, hides behind cover and peeks out to shoot.
  They aim where you are running, may jump aside when you aim at them, duck for cover when hit, and lob bombs if you hide behind a wall
  (a bomb breaks weak blocks, like the ones you build).

Waves keep growing on every level: each wave has more robots than the one before, with no top limit. More of them come onto the
field at once as the waves go up; if the phone starts to struggle, new robots wait at the edge until some are blasted, so the game stays smooth.

## Weapons

Switch weapons any time: phone **SWAP**, controller **Y** (next) / **X** (back), keyboard **1** to **6**, **Q** or the mouse wheel,
TV remote **4** or **CH+** / **CH-**. The weapon bar shows which one you hold.

| Weapon | What it does |
|---|---|
| Blaster | the trusty all-rounder |
| Rapid | fires very fast; hold it too long and it gets too hot, so let it cool |
| Scatter | seven shots at once, strong up close |
| Long Shot | zooms in, reaches far and goes through up to three robots |
| Bomb | lobs a bomb that bursts where it lands, hitting every robot nearby and breaking weak blocks |
| Zapper | lightning that jumps from robot to robot |

## Change your look

Tap **MY LOOK** on the menu (controller: Back / Select, keyboard: L) to dress up your player: shirt colour, a picture on the
shirt (stripes, star, heart, lightning, robot or number 7), pants, skin (including robot metal and alien green), hair and hair colour,
a hat (cap, crown, helmet, beanie, party hat or robot antenna) and something on the face (sunglasses, goggles, robot visor or moustache).
Tap **SURPRISE ME!** for a random look. Your look is saved on the device and your blaster arm wears your shirt colour.

When you play with friends, everyone sees each other's look. In TEAM VS TEAM each player also wears a red or blue team vest and
armbands, so teams are easy to tell apart. Robots keep their usual look.

## Play with friends

Tap **PLAY WITH FRIENDS** on the menu (controller: Y). It works in the Android app and in the browser version,
and app and browser players can be in the same game.

1. One player taps **HOST A GAME** and picks the game: **TEAM VS BOTS** (everyone together against the robot waves)
   or **TEAM VS TEAM** (red against blue). For team vs team the host also picks the **ROUND** time (5, 10, 15, 20 or 30 minutes;
   the team with the most points when time runs out wins, equal points is a draw), how many players can be on each team
   (**PER TEAM**: 1 to 8, or any number), and ROBOT HELPERS for two robots on each team (their points count too).
   The host's screen shows a 4-letter **game code**.
2. The others tap **JOIN A GAME**:
   - **in a browser on the same Wi-Fi as a host with the app** (the sure way): open the address shown on the host's screen after
     HOST A GAME, like `http://192.168.1.20:47800`, type a name and tap JOIN A GAME. The game comes straight from the host's phone:
     no internet, no code, and always the same version;
   - in the app on the same Wi-Fi, tap the host's game in the list (no internet needed), or type the game code;
   - from a browser anywhere else, type the game code. This needs internet, and some home and mobile networks block it;
     the game then says so on both screens.
3. The host taps **START**. Friends can also join a game that has already started.

Everyone needs v1.0.18 or newer (the version with the bigger maps). An older app can't join a newer one, and the game says to update it.

On Android 17 and newer the app asks once to allow *Nearby devices*: tap **Allow**, or the phones can't find each other on the Wi-Fi.
Game codes use the free [PeerJS](https://peerjs.com/) service to connect devices; the game itself then goes directly between them.
There is no relay server, so a code can't work when the two networks don't let devices link up directly.

## Hide and seek (Sorok-Sorok)

Tap **NEW: HIDE AND SEEK** on the menu (or open **https://roslimukhriz207-ai.github.io/perang-robot-kotak/sorok.html**).
It is a separate, gentle game in the same app for ages 6 to 8: nobody shoots anyone. Bushes and corn can be walked into to hide,
and the red-and-white pole in the middle is home base.

- **I SEEK**: count with your eyes closed, then find the robots hiding around the place. Walk close to a robot to find it.
  On EASY a HOT / COLD meter shows how close you are and robots giggle when you are near; **HINT** (3 per round) shows an arrow.
- **I HIDE**: run and hide before the seeker robot finishes counting. If it sees you, run! Touch the red pole to be **SAFE**.
- **PLAY WITH FRIENDS**: friends take turns being the seeker.
  - **ONE PHONE**: 2 to 6 players. Each hider takes the phone, hides and taps **HIDE HERE**; then the seeker gets the phone and looks.
  - **EVERYONE HAS A PHONE**: one phone taps **OPEN A GAME**, the others tap **JOIN A GAME** (same Wi-Fi in the app, or the 4-letter code
    with internet). Robot hiders can join too. The seeker changes every round. Hide and seek games don't show up in the battle's game list.
- **Rewards**: 1 to 3 stars a round. Stars unlock 12 stickers (**MY STICKERS**) and two more places: Village (6 stars) and Corn Farm (15 stars).
- **Kid-safe**: no chat, no ads, no purchases. Stars, stickers and settings stay on the device. Players see only each other's names and looks.
- Your **MY LOOK** character and the language choice are shared with the battle game.

| | Phone | Controller | Keyboard + mouse |
|---|---|---|---|
| Walk | left thumb | left stick | W A S D |
| Turn the camera | right thumb | right stick | drag with the mouse, or Q / E |
| Jump | JUMP | A | Space |
| Hint (seeker) | HINT | X | H |
| Hide here (one phone) | HIDE HERE | Y | Enter |
| Pause | II or phone Back | Start | Esc |

## Install on an Android phone

1. On the phone, open **[the latest release](../../releases/latest)** and tap **PerangRobotKotak.apk** to download it.
2. Open the downloaded file. If the phone asks, allow your browser to *install unknown apps*.
3. Tap **Install**, then open **Perang Robot Kotak** from the home screen.

Direct download link: `https://github.com/roslimukhriz207-ai/perang-robot-kotak/releases/latest/download/PerangRobotKotak.apk`

To update, download and install the newest release the same way; it replaces the old one and keeps your best score.

The game was first called *Block Battle*. Versions up to v1.0.9 still show that name; it is the same app, so a newer version installs over it.

## Play in a browser instead

Open **https://roslimukhriz207-ai.github.io/perang-robot-kotak/**. In Chrome on Android, use the menu > **Install app**
(or **Add to Home screen**) to get an icon that also works offline.

The browser version used to be at `roslimukhriz207-ai.github.io/block-battle/`. That address no longer works, so add the new one to the home screen again.

## Controls

| | Phone | Controller | TV remote | Keyboard + mouse |
|---|---|---|---|---|
| Walk | left thumb (drag) | left stick | ▲ ▼ | W A S D |
| Look / turn | right thumb (drag) | right stick | ◀ ▶ | mouse |
| Blast | FIRE (hold, slide to aim) | RT / R1 | OK | left click |
| Build a block | BUILD | LT / L1 | red or 1 | right click / E |
| Jump | JUMP | A | green or 2 | Space |
| Change weapon | SWAP | Y / X | 4, CH+ / CH- | 1 to 6, Q, mouse wheel |
| Turn around | | | yellow or 3 | |
| Pause | II or phone Back | Start | Back or 0 | Esc |

A Bluetooth game controller paired with the phone also works inside the app.

## Bahasa Melayu

Dibuat oleh Muhammad Morris Banyang di Kajang, Selangor, Malaysia.

**Perang Robot Kotak** ialah permainan tembak robot dalam dunia blok, dilihat dari mata pemain sendiri. Berjalan dalam dunia blok,
tembak gelombang robot kartun (robot pecah jadi kiub kecil) dan susun blok untuk berlindung. Ada enam senjata. Setiap gelombang ada lebih banyak robot daripada
gelombang sebelumnya, tanpa had, dan setiap gelombang ke-5 ada robot bos.
Permainan ini dibuat untuk pemain kecil: ada tahap MUDAH, tembakan robot perlahan dan boleh dielak, bantuan membidik dan hati yang penuh semula.

**Tukar bahasa:** di menu utama, tekan **BAHASA MELAYU** atau **ENGLISH**. Pilihan itu disimpan dalam telefon.
Kali pertama dibuka, permainan guna Bahasa Melayu.

### Cara main

- **MAIN**: main seorang diri melawan robot. Pilih **Peta** dengan butang anak panah, dan pilih **Tahap** MUDAH, BIASA atau SUSAH.
  Setiap peta kini 98 x 98 blok: bandar lama di tengah, dengan pintu gerbang di setiap sisi dan kawasan baru di sekelilingnya.
- **SUSAH**: robot bekerjasama. Lampu merah pada antena: robot meluru ke arah kamu. Hijau: menyelinap ke tepi atau belakang kamu.
  Biru: penembak jitu yang duduk jauh dan menyorok di sebalik dinding. Robot juga mengelak bila dibidik dan membaling bom kalau kamu menyorok.
- **Senjata**: tekan **TUKAR** di telefon (alat kawalan **Y** / **X**, papan kekunci **1** hingga **6** atau **Q**, remote TV **4**).
  LASER, LASER LAJU (jangan tembak terlalu lama, nanti panas), SERAK (tujuh tembakan sekali gus), JARAK JAUH (zum dan tembus tiga robot),
  BOM (meletup di tempat ia jatuh) dan KILAT (melompat dari robot ke robot).
- **Di telefon**: seret ibu jari kiri untuk berjalan, seret ibu jari kanan untuk lihat sekeliling. Tekan lama **TEMBAK** untuk menembak,
  **LOMPAT** untuk melompat, **BINA** untuk buat blok dan **II** untuk rehat. Pusingkan telefon ke tepi supaya nampak lebih jelas.
- **GAYA SAYA**: tukar warna baju, gambar pada baju, seluar, kulit, rambut, topi dan muka. Tekan **CUBA NASIB!** untuk gaya rawak.
  Gaya kamu disimpan dalam telefon, dan kawan-kawan nampak gaya kamu bila main bersama.
- **MAIN DENGAN KAWAN**: satu pemain tekan **BUKA PERMAINAN** dan pilih **PASUKAN LAWAN ROBOT** (semua sama-sama lawan robot) atau
  **PASUKAN LAWAN PASUKAN** (merah lawan biru). Skrin hos tunjuk **kod permainan** 4 huruf. Kawan-kawan tekan **SERTAI PERMAINAN**:
  dalam aplikasi, tekan permainan hos dalam senarai Wi-Fi, atau taip kod permainan. Hos tekan **MULA**.
  **Kawan yang guna pelayar**: guna Wi-Fi yang sama dan buka alamat di skrin hos, contohnya `http://192.168.1.20:47800`. Tak perlu
  internet atau kod. Kod permainan dalam pelayar perlu internet, dan sesetengah rangkaian menyekatnya.
  Semua telefon perlu versi v1.0.18 atau lebih baharu (versi peta besar).

### Sorok-Sorok

Tekan **BARU: SOROK-SOROK** di menu utama. Ini permainan sorok-sorok yang lembut untuk umur 6 hingga 8 tahun, tanpa tembak-menembak.
Kamu boleh masuk ke dalam semak dan jagung untuk menyorok. Tiang merah putih di tengah ialah "rumah".

- **AKU CARI**: tutup mata dan kira, kemudian cari robot yang menyorok. Pergi dekat robot untuk JUMPA. Pada tahap MUDAH ada meter
  PANAS / SEJUK dan robot ketawa kecil bila kamu dekat. **PETUNJUK** (3 kali) tunjuk anak panah.
- **AKU SOROK**: lari dan sorok sebelum robot pencari habis mengira. Kalau robot nampak kamu, lari! Sentuh tiang merah untuk **SELAMAT**.
- **MAIN DENGAN KAWAN**: kawan-kawan ambil giliran jadi pencari.
  - **SATU TELEFON**: 2 hingga 6 pemain. Setiap penyorok ambil telefon, sorok dan tekan **SOROK SINI**; kemudian beri telefon kepada pencari.
  - **SETIAP ORANG ADA TELEFON**: satu telefon tekan **BUKA PERMAINAN**, yang lain tekan **MASUK PERMAINAN** (Wi-Fi sama dalam aplikasi,
    atau kod 4 huruf dengan internet). Robot sorok boleh ikut main. Pencari bertukar setiap pusingan.
- **Hadiah**: 1 hingga 3 bintang setiap pusingan. Bintang membuka 12 pelekat (**PELEKAT SAYA**) dan dua tempat baru: Kampung (6 bintang)
  dan Kebun Jagung (15 bintang).
- **Selamat untuk kanak-kanak**: tiada sembang, tiada iklan, tiada pembelian. Bintang dan pelekat disimpan dalam telefon sahaja.

### Pasang di telefon Android

1. Di telefon, buka **[keluaran terbaru](../../releases/latest)** dan tekan **PerangRobotKotak.apk** untuk muat turun.
2. Buka fail itu. Kalau telefon tanya, benarkan pelayar *memasang aplikasi yang tidak diketahui*.
3. Tekan **Pasang** (Install), kemudian buka **Perang Robot Kotak** dari skrin utama.

Untuk kemas kini, pasang keluaran terbaru dengan cara yang sama. Skor terbaik dan gaya kamu kekal.

Atau main dalam pelayar: **https://roslimukhriz207-ai.github.io/perang-robot-kotak/**

## How this repo works

- `web/` is the whole game: one `index.html` plus three.js, a pixel font and icons. It runs offline.
  All the game's words are in English in the code; the `TR` table near the top of the script holds each one with its Bahasa Melayu
  version, and `tr()` picks the chosen language. Messages sent to friends stay in English, so every version can read them.
- `android/` wraps `web/` into an Android app with [Capacitor](https://capacitorjs.com/).
  `LanCore.java` and `LanNetPlugin.java` are the small network helper for playing with friends: the host phone listens
  on TCP port 47800 and announces its game on UDP port 47801; the game talks to it as `Capacitor.Plugins.LanNet`.
  `LanWeb.java` answers browsers on the same port while a game is hosted: it hands out the game's own files (nothing else on the
  phone) and carries the game's messages over a WebSocket.
  The host runs the robots and the score; each phone moves its own player and sends where it is.
- Every push to `main` makes GitHub build a new APK (`.github/workflows/android.yml`) and put it on the
  Releases page, and update the web version on GitHub Pages (`.github/workflows/pages.yml`).
- The app's signing key lives in the repo's Actions secrets (`BB_KEYSTORE_BASE64`, `BB_KEYSTORE_PASSWORD`),
  so every build is signed the same way and updates install over the old version. Keep those secrets.

## Credits

- [three.js](https://threejs.org/) r128, MIT licence.
- [PeerJS](https://peerjs.com/) 1.5.5, MIT licence (`web/peerjs-LICENSE.txt`), for game codes.
- [Press Start 2P](https://fonts.google.com/specimen/Press+Start+2P) font by CodeMan38, SIL Open Font Licence 1.1.
- All textures, robots, sounds and the icon are drawn in code for this game.
