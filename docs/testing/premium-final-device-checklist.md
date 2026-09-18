# AlphaPics premium upgrade — physical-device acceptance

Automated green gates do not establish phone touch latency or visual quality. No device was
attached to ADB on 2026-09-15. Use the fresh final APK identified by the final handoff hash,
not the earlier Phase B/C artifacts. Status: PHYSICAL DEVICE VERIFICATION REQUIRED.

1. Cold-launch, return from Recents, rotate, enable large font. No white flash, blocked navigation,
   clipped primary buttons, or unexpected Home banner/ad. The original AlphaPics identity stays.
2. Home Edit Photo and Camera: select/cancel, deny/grant permissions, retake, return to Home.
   Filters/Portrait/Background/Crop and Collage/Resize/Convert/Product open the labeled real tool.
3. On a 12–24MP textured image, drag Exposure/Contrast/Saturation, HSL and Grade continuously.
   Check the PHOTO follows, not just the slider thumb; no blurry 2–3s catch-up, old final frame,
   frozen drag or misleading processing status. Repeat with a heavy spatial effect.
4. Tap filters rapidly, move intensity, favorite and revisit more than 48 entries. Thumbnails
   recover, selected result stays correct; one filter tap/drag is one Undo step.
5. Perform 20 mixed edits. Undo each, then Redo each; inspect text typing, watermark, brush and
   crop grouping. No lost/extra history step when switching inspectors or cancelling gestures.
6. Pinch in/out, pan, double tap, switch tools: viewport persists where intended, percentage
   updates promptly. Crop allows moving/zooming beneath its frame without escaping to Home.
   Export contains document crop, not incidental display viewport movement.
7. Move/scale/rotate selected Text, Sticker and Shape. Duplicate/delete target the selected object.
   Long Draw/Retouch/Mask strokes continue, release commits once; interrupted strokes recover.
8. Portrait: align manual guide/Find face before Skin, 2D Reshape, Beauty or Makeup. Test zero
   strength, Undo, uneven lighting and off-center faces. These are manual regional foundations,
   not 3D face reconstruction or precise iris/anatomical cosmetics.
9. Background: people-only removal, manual edges, solid/photo fill, blur and expanded formats.
   Inspect hair/alpha edges and output dimensions. General-object segmentation is not promised.
10. Export JPG/PNG/WebP/PDF, including transparency and original dimensions. Repeat Export taps,
    cancel midway, retry. Check gallery persistence, installed quick-share apps and native More;
    recipients open the correct MIME/content URI without a missing-file error.
11. Resize a small image without enlargement; Convert/Info honors format/EXIF/orientation.
    Collage and Product previews follow control changes and match high-resolution output.
12. Protected Compress Target Size/Quality, transparent PNG, Batch up to 20, History, Save/Share,
    ads/rewards/tokens and daily rollover retain their existing behavior. No Local Video entry.

Record device/Android version, image dimensions, screen recording and exact reproduction steps
for any problem. Separate observed touch latency/jank from host benchmark numbers. Phone approval
is still needed even when every automated test and screenshot passes.
