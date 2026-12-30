# C4 component diagram

The components inside The Doctor Who Mod, which runs on Minecraft with Fabric Loader and Fabric API.

```mermaid
flowchart TB
    player(["<b>Player</b><br/>[Person]"])

    subgraph client["Logical client (src/client)"]
        screens["<b>Screens and HUD</b><br/>[gui, render]<br/>Waypoint, ARS, chalkboard and sonic interfaces"]
        sound["<b>Sound</b><br/>[sound]<br/>Travel audio and TARDIS hum"]
        renderers["<b>Renderers and models</b><br/>[render, model]<br/>Draws synced block entity and entity state"]
        portalRender["<b>Portal renderers</b><br/>[render.portal, boti, soto, vortex]<br/>Views through TARDIS doors and the vortex"]
        clientNet["<b>Client networking</b><br/>[network]<br/>Dispatches S2C payloads"]
        analytics["<b>Analytics delivery</b><br/>[analytics]<br/>Sends queued sonic events (switched off in code)"]
    end

    subgraph server["Server and common (src/main)"]
        items["<b>Items and sonic</b><br/>[item, actions]<br/>Sonic screwdriver, remote, guide and other items"]
        blocks["<b>Blocks and block entities</b><br/>[block]<br/>TARDIS exterior, consoles, doors and decorative blocks"]
        payloads["<b>Payloads and handlers</b><br/>[network]<br/>Validates C2S requests, defines S2C messages"]
        logic["<b>TARDIS logic</b><br/>[tardis.logic]<br/>Doors, locks, circuits, travel, landing"]
        interior["<b>TARDIS interior</b><br/>[tardis.interior]<br/>Interior dimension, plots, room placement"]
        data["<b>TARDIS data</b><br/>[tardis.data]<br/>Loads and saves the state of each TARDIS"]
        streaming["<b>Portal streaming</b><br/>[tardis.portal, boti, soto]<br/>Samples both sides of a door for subscribers"]
        guide["<b>Field guide and advancements</b><br/>[guide, advancement]<br/>Guide entries and player progress"]
        world["<b>World and structures</b><br/>[world]<br/>Skaro, Mondas, structures, radiation, battles"]
        entities["<b>Entities</b><br/>[entity]<br/>Daleks, Cybermen, Angels, Thals and fauna"]
        config["<b>Config</b><br/>[config]<br/>config/dwm.json, read by blocks and portals"]
    end

    save[("<b>World save</b><br/>[External]<br/>JSON files in tardis_data")]
    mixpanel["<b>Mixpanel</b><br/>[External system]<br/>Analytics service"]

    player -->|uses menus| screens
    player -->|uses| items
    player -->|uses| blocks

    screens -->|sends actions| clientNet
    clientNet -->|opens| screens
    clientNet -->|plays travel audio| sound
    clientNet -->|feeds ghost chunks and entities| portalRender
    renderers -->|draws doors with| portalRender

    clientNet -->|C2S payloads| payloads
    payloads -->|S2C payloads| clientNet

    items -->|invokes| logic
    blocks -->|delegates to| logic
    payloads -->|calls| logic
    payloads -->|subscribes viewers| streaming
    streaming -->|sends chunk and entity snapshots| payloads
    streaming -->|samples rooms| interior
    logic -->|builds rooms| interior
    logic -->|reads and writes| data
    logic -->|grants progress| guide
    world -->|spawns mobs| entities

    data -->|persists| save
    analytics -.->|would POST events| mixpanel

    classDef external fill:#e3e5e9,stroke:#4f5b6d,color:#17202e
    classDef person fill:#17365f,stroke:#17365f,color:#fff
    class save,mixpanel external
    class player person
```

## Reading the diagram

- Boxes are components, labelled with their packages under `com.adamkali.dwm`. Grey nodes are external systems.
- A dashed arrow is a path that is currently inactive: `DWMReference.IS_ANALYTICS_ENABLED` is `false`.
- The client also loads `src/main`, and single-player runs both sides in one process.
- Only the main runtime relationships are shown. Commands, sound registration, datagen, GameTests and startup wiring are left out.
