# Configuration

Open Pulse Circuit from the TV launcher and use the remote to change settings. Choices are persisted locally and take effect when the next screensaver session begins. The original color and motion choices have a `Random` value; `Randomize all` selects every setting again each time the dream starts.

| Key | Type | Choices | Default |
|---|---|---|---|
| `arena` | choice | `midnight`, `violet`, `ember`, `random` | `midnight` |
| `density` | choice | `few`, `handful`, `many`, `ton`, `schools`, `random` | `many` |
| `geometry` | choice | `mixed`, `triangles`, `diamonds`, `hexagons`, `random` | `mixed` |
| `motion` | choice | `slow`, `steady`, `fast`, `random` | `steady` |
| `palette` | choice | `cyan`, `magenta`, `lime`, `amber`, `random` | `cyan` |
| `pulse` | choice | `calm`, `balanced`, `rapid`, `random` | `balanced` |
| `brightness` | choice | `dim`, `balanced`, `bright`, `random` | `bright` |
| `randomize_all` | boolean | `true`, `false` | `false` |

## Rendering controls

| Key | Choices | Default |
| --- | --- | --- |
| `scene_depth` | `shallow`, `layered`, `deep` | `layered` |
| `camera` | `still`, `drift`, `travel` | `drift` |
| `bloom` | `off`, `soft`, `bright` | `soft` |
| `trail` | `short`, `balanced`, `long` | `balanced` |
| `render_quality` | `efficient` (720 pixels wide), `balanced` (960), `high` (1440), `ultra` (1920) | `balanced` |
| `frame_rate` | `24`, `30`, `60` | `30` |

The rendering surface keeps the display aspect ratio. The width is a maximum and never exceeds the window width. Android scales it to the display. Frame rate is a cap, and slower GPUs may draw fewer frames. Use Efficient and 24 fps on slower TVs. These controls are available through the same settings provider as the original options. Existing preferences remain in place during an upgrade.

Scene depth changes camera height and how much of the circuit is visible. Camera motion changes the view from a fixed angle to gentle movement or continuous travel. Shape density changes component spacing. Geometry changes chip footprints. Arena changes the ambient surface color. Bloom changes the trace halos, and trail changes the width of traveling light packets.

The app-owned content provider authority is `com.jeremykenedy.pulsecircuit.settings`:

- `content://com.jeremykenedy.pulsecircuit.settings/schema` returns `key`, `title`, `type`, `default`, `choices`, and `randomAllowed` columns.
- `content://com.jeremykenedy.pulsecircuit.settings/settings` returns saved `key` and `value` pairs.
- Updates use `ContentValues` fields `key` and `value` at the `settings` URI. Unsupported keys and values are rejected.

The provider currently has no read or write permission restriction. A host app must deliberately implement this contract to expose these options; declaring the provider alone does not add host-app controls. Do not treat this provider contract as permission to expose unrelated device state.
