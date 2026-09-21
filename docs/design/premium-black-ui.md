# Premium black AlphaPics — implementation brief

2026-09-21; based on verified `e976c01`, branch `design/premium-black-ui`.
Product Design context/brief and audit framework used. Native Compose extension only;
no website, prototype runtime, new processor or generated replacement photography.

## Source review and design decision

All 29 supplied PNGs were opened and individually inspected. They are portrait-oriented
images: seven professional, five fashion, three celebrations, two couples, two creative,
two wedding, two travel, three lifestyle, one fitness, one pet and one graduation image.
The exact mapping and visual descriptions are in `design-assets/curated-mapping.csv`.
Original files remain untouched and ignored by Git. App copies preserve aspect ratio,
contain no invented content, and use bounded 480×720 WebP encoding. Hashes and sizes are
recorded in `design-assets/curated-asset-report.json`.

## Target experience / before-code gate

1. Home: AlphaPics AI header; compact three-photo editorial opening with Edit Photo/Camera;
   slim existing editor shortcuts; Trending rail visible sooner; compact protected essentials;
   varied category rails and working studio routes. No advertising banner or Video entry.
2. Looks: large concise heading, a short inspiration disclosure, Trending and all eleven
   subject-based collections, portrait-shaped photos, short titles and See more. Adaptive
   two-column grids preserve all entries on narrow/landscape/large-type displays.
3. Portrait: working Portrait Retouch action plus Professional, Fashion, Wedding, Couples,
   Celebrations and Graduation photo collections. Not one short rail above an empty screen.
4. Tool library: existing real destinations; pure-black backdrop and compact neutral surfaces.
5. Card details: exact inspiration photo, short title, explicit explanation that the action
   applies color/tone only—not people, clothing, poses or scenes. Use color look opens the
   existing gallery→editor route and creates the existing single Undo step. Cancel/Back do
   not edit the active photo. No fake generation buttons or invented AI capability.
6. Icon: symbol-only adaptive foreground within safe zone, black background, matching legacy
   and themed variants. Launcher label AlphaPics; in-app brand remains AlphaPics AI.

Pure black #000000 is the canvas and chrome. Photo rails have no navy card shell; captions
sit on black. Neutral #101010/#202020 surfaces only where boundaries help interaction.
Blue is reserved for actions/selection; restrained purple belongs to the existing identity.
Images retain portrait proportions instead of face-clipping landscape crops. Minimum 48dp
interactive controls; wrap titles where needed; typography scales; system insets respected.

## Safety and acceptance

Before-state check: the current Home and discovery flow reran successfully (9 tests,
`premium-black-before.log`). Home's large repeated demo, numbered landscape cards and
Portrait's single rail leave the supplied collection undiscoverable. Existing navigation,
real route dispatch and saved state are retained. Product Design review of these three
states confirmed the priority: diverse portrait photos, shorter captions, neutral chrome,
honest capability wording. Automated screenshot review cannot certify TalkBack or phone speed.

Preserve IDs of working filter recipes and all editor/history/preview/export behavior.
Consumer copy removes “Local” wording; internal type names/comments remain implementation
details. Protected-system files may only receive explicitly necessary consumer-copy changes,
not behavioral changes. Keep applicationId, signing, permissions and ad/token logic intact.

Tests cover all 29 resources, valid recipes, honest detail→picker action, cancel/back,
restoration, category reachability, launcher label/icon, and pure-black tokens. Follow the
existing JUnit/Robolectric conventions using test-first changes (Kotlin testing skill).
Review each intentional screenshot change before copying exact references, then full gate.
Physical-device scrolling, TalkBack, launcher masks and real picker/editor performance remain
separate from host verification.
