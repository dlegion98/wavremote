# Changelog

## 1 December 2026

New
- Folding phones and tablets. When you unfold the phone (or use a tablet), the app switches to a wide layout by itself, and back again when you fold it, without losing your place.
  - The tabs move from the bottom bar to a rail down the left side.
  - Overview shows two columns: status, map and charts on the left; quick controls, favourites, top clients, tools and details on the right.
  - Devices shows the list on the left and the chosen device's details in a panel on the right, instead of a pop-up sheet.
  - Wi-Fi, More, every settings page, sign-in and the router search are centred at a comfortable width instead of stretching edge to edge.
- Folded, the app looks and works exactly as before.

Improved
- The open device, your search and the filter on Devices are kept when you fold or unfold the phone, and the list keeps its scroll position.
- The app no longer restarts its screen if the display density changes when you switch screens.
- Screen readers now announce the tabs as tabs and say which one is selected.

Notes
- Home-screen widgets already stretch to fill the wider unfolded sizes, so they're unchanged.

## 25 November 2026

New
- Network health on the Overview: tells you what's wrong in plain words (internet down and why, a mesh point offline or with a weak link, DNS failing, router overloaded, default password, Wi-Fi with no password, devices with weak signal) with a button to fix it. "Run a full check" tests the cable, your provider, DNS, Wi-Fi and router load.
- Restart any mesh point on its own, or restart everything at once (More).
- Android: notifications when the internet goes down or a mesh point goes offline (with alerts switched on).

## 23 November 2026

New
- Built-in Tailscale (Android and iPhone). Switch it on under More, Settings, VPN, Away from home (or on the sign-in screen), sign in to your Tailscale account, and the app reaches your router from anywhere. No separate VPN app needed. Your home server still has to share 192.168.20.0/24 on Tailscale.

## 22 November 2026

New
- Away from home. The app, widgets and new-device alerts now work when you're out, through a VPN to your home network (Tailscale or ZeroTier). A new page, More, Settings, VPN, Away from home, explains the setup and tests the connection.
- A banner on every tab shows when you're connected away from home.

Improved
- The app reconnects by itself when your phone moves between home Wi-Fi and a VPN.
- Clearer messages when the router can't be reached, saying whether to join the Wi-Fi or turn on the VPN.

## 15 November 2026

New
- Favourites. Open a device and tap the star to keep it at the top of the Devices list. Favourites also get their own section on Home, showing whether each one is online, and a Favourites filter on Devices.
- Device history. The app now remembers when each device was last online, so offline devices show "Last online 3 hours ago" instead of just "offline". Each device also shows the date the app first noticed it. This is stored on your phone only and starts from this update.

Improved
- Tapping a device on Home (Favourites or Top clients) now opens that device directly.
- Tap an IP or MAC address in a device's details to copy it.
- The Devices list remembers the sort order you chose.
- The exported device list includes favourite and last online columns.
- Screen readers now announce switches and tick boxes properly, with their on or off state.
