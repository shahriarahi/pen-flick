# Pen Flick — Desk Duel

A 2D top-down pen-flicking game for the browser, built with HTML5 Canvas and the [Matter.js](https://brm.io/matter-js/) physics engine.

Flick your pen into the computer's pen and knock it off the desk — but if your **own** pen slides off, you lose instantly.
Like a real pen, a pen falls as soon as more than half of it hangs over the edge.

## Play

Download or clone the repo and open `www/index.html` in a modern browser. No build step, server or
internet connection is needed: Matter.js and the font are bundled in `www/vendor/`.

**Controls:** press on your pen, drag **backwards** like a slingshot, and release.
Grab near the ends of the pen to add spin. `Esc` or right-click cancels a shot
(in the Android app, the back button does).

## Android app

The game is packaged as an Android app with [Capacitor](https://capacitorjs.com/), which runs the
same `www/` files inside an Android WebView. The app runs fully offline, in landscape, with the
status and navigation bars hidden. The back button cancels an aim, then leaves the match, then
sends the app to the background.

You need [Node.js](https://nodejs.org/) 22+ and [Android Studio](https://developer.android.com/studio).

```bash
npm install          # Capacitor and the bundled libraries
npm run sync         # copy www/ into the Android project (run after every change to www/)
npm run open         # open android/ in Android Studio, then press Run
```

To try it on a phone, turn on *Developer options → USB debugging* and plug it in. Android Studio
lists it next to the Run button. For the Play Store, use *Build → Generate Signed App Bundle*.

### Sharing an APK

A signed release APK can be sent to friends and installed directly (they allow "Install unknown
apps" when asked). Release signing reads `android/keystore.properties`, which git ignores:

```properties
storeFile=C\:/path/outside/the/repo/penflick.jks
storePassword=...
keyAlias=penflick
keyPassword=...
```

```bash
npm run sync
cd android && ./gradlew assembleRelease   # -> android/app/build/outputs/apk/release/app-release.apk
```

Keep the keystore and its passwords backed up: every update must be signed with the same key, and
raise `versionCode` in `android/app/build.gradle` for each new version. Without `keystore.properties`
the build makes an unsigned APK that phones refuse to install. A phone that has the debug build from
Android Studio must uninstall it before installing the release build, because the keys differ.

On phones, the grab area around your pen widens to finger size (`TOUCH_TARGET_PX` in `config.js`).
The app requires Android 7.0 (API 24) or later and a WebView based on Chromium 60 or later.
The active provider can be Chrome or Android System WebView, depending on the device. If the
WebView is too old, the app shows an update page with Play Store links for both providers.

The app ID is `io.github.shahriarahi.penflick` (in `capacitor.config.json` and
`android/app/build.gradle`). It can't be changed after the first Play Store upload.

## Features

- **Six pens with different physics:** Standard Ballpoint, Heavy Fountain Pen, Lightweight Marker,
  Clicky Gel Pen, Wooden Pencil and Tactical Metal Pen. Each has its own mass, desk friction, bounce and reach.
- **Realistic rendering:** canvas gradients, metallic parts and soft shadows, lit consistently as pens rotate,
  on a procedurally generated wooden desk.
- **Slingshot aiming:** a curved arrow that shows launch direction and spin, plus a green-to-red power meter.
- **Three AI difficulties.** Medium and Hard pick their shots by rehearsing them in a hidden copy of
  the physics world. The simulation is deterministic, so each rehearsal previews the real shot exactly.
  - *Easy* aims roughly (up to 12° off) with a hit-or-miss force, and avoids flicking its own pen off.
  - *Medium* rehearses a small set of shots near the centre line to find a knockout, otherwise it plays a
    safe push. Its aim and force wobble slightly.
  - *Hard* searches angled and spinning shots for a knockout. If none exists, it scores the positions its
    shots would leave and checks the best ones against your possible replies. Then it plays a position you
    can't knock it off from, if one exists.
- **Parallel thinking:** the computer's rehearsals run in Web Workers, one per spare CPU core (up to 4).
  The search is split into independent shot lines that run ahead in parallel, and their results are
  committed in their original order, so the computer chooses exactly the same shots as it would one rehearsal
  at a time. Opened straight from disk, where browsers don't allow workers, it uses the main thread.
- **Fair starts:** the first move alternates between you and the computer. The starting layout is re-rolled
  until the first shooter has no knockout on the opening shot.
- Turn-based play: input is locked until both pens come to a complete stop.
- Your name: type it on the menu and it's remembered on that device. Leave it empty to play as "You".

## Project structure

```
www/index.html      page, menus and HUD
www/style.css       UI styling (including safe areas for phone notches)
www/js/utils.js     math and colour helpers
www/js/config.js    ALL tuning: pen physics, flick strength, AI settings
www/js/native.js    Android app glue: detects the app, handles the back button
www/js/physics.js   Matter.js world, pen bodies, flick impulses, fall-off test
www/js/renderer.js  canvas drawing: desk, pens, aiming UI, effects
www/js/input.js     slingshot drag input (mouse, pen and touch)
www/js/ai.js        computer opponent
www/js/ai-pool.js   Web Worker pool that runs the AI's rehearsals in parallel
www/js/ai-worker.js the worker: loads the physics and AI code and runs rehearsal jobs
www/js/main.js      turn state machine, game loop, menus
www/vendor/         bundled Matter.js, Capacitor runtime and Fredoka font (`npm run vendor`)
android/            Android Studio project generated by Capacitor
capacitor.config.json  app name, app ID, full-screen and safe-area settings
```

## Tuning

Everything adjustable lives in [`js/config.js`](www/js/config.js), with comments explaining each Matter.js parameter.
For example, `frictionAir` acts as desk friction in this top-down view, and a pen slides roughly
`launch speed / frictionAir` units before it stops.
