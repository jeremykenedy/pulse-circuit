# Architecture

Pulse Circuit uses an Android `GLSurfaceView` and an OpenGL ES 2.0 fragment shader. The preview and DreamService share the same renderer. A full-screen triangle strip supplies the surface. Elapsed monotonic time drives the scene, without recorded video or downloaded media.

Pulse Circuit ray marches repeated three-dimensional chip geometry above a circuit surface. Finite differences supply surface normals for diffuse, metallic and grazing-angle lighting. Raised metallic pins, fine traces and traveling emission packets illuminate the board. Etched component surfaces contain embedded lights. Component spacing, footprints, camera height, pulse duration and ambient color use the saved controls.

`RenderOptions` supplies the additional settings values to both the native menu and settings provider. Existing option resolvers retain original preference keys. GPU surface width and frame rate have explicit bounds. A GL context can be restored after a pause. The view pauses its render thread when the preview or dream stops.

The installer runs separately from the app. The Android runtime has no network permission or third-party runtime dependencies. The bundled shader and generated glyph atlas are local.
