<div align="center">

# Extended Time
### Real-Time Day Cycles & Advanced Time Control

[![NeoForge](https://img.shields.io/badge/NeoForge-1.20+--1.21+-orange?style=for-the-badge)](https://neoforged.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Available-white?style=for-the-badge&logo=fabric)](https://fabricmc.net/)
[![Forge](https://img.shields.io/badge/Forge-Available-red?style=for-the-badge)](https://files.minecraftforge.net/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](https://opensource.org/licenses/MIT)

**Extended Time** gives you total control over the duration of a Minecraft day. Whether you want a realistic **24-hour cycle**, a 1-hour "long day," or a custom duration, this mod handles it with precision.

[Report a Bug or Suggest a Feature](https://github.com/Dreyka-Oas/Extended-Time/issues)

</div>

**`✅ SERVER-SIDE ONLY: This mod does not need to be installed on the client. Players can join your server with a vanilla client.`**

---

## 🚀 How It Works & Core Features

### The Smooth Ticking Engine
Unlike basic time commands that "skip" ticks causing laggy sun movement, **Extended Time** uses a precise **Accumulator Algorithm**.
It calculates exactly how much time to add per tick. If the day is slowed down, it waits to accumulate exactly **1 tick** before applying it, ensuring the **smoothest possible sun movement** achievable server-side without any client modifications.

### Key Features
*   **Custom Duration**: Set the day length to any number of minutes (Vanilla is 20 min).
*   **Real-Time Sync**: Synchronize the Minecraft sun with your actual server/computer clock (IRL Time).
*   **Smart Presets**: Quickly switch between popular modes (24h, 1h, 12h, etc.).
*   **Automatic Gamerule Handling**: Automatically manages `doDaylightCycle` to prevent conflicts.
*   **Persistent Config**: Settings are saved automatically and persist after restarts.
*   **Zero Lag**: Extremely lightweight arithmetic logic.

<br>

## 🕰️ Time Logic Explained

Vanilla Minecraft runs on a 20-minute cycle (24,000 ticks). **Extended Time** decouples the game time from the tick rate.

| Setting | Effect on Game |
| :--- | :--- |
| **Vanilla** | 20 minutes (1 Game Tick = 1 Time Tick). |
| **60 Minutes** | Time passes **3x slower**. Great for building without constant night. |
| **1440 Minutes** | **24 Hours Real-Time**. 1 second IRL = 1 second in-game. |
| **Sync RealTime** | The sun position matches your local clock (e.g., Sun at zenith at 12:00 PM). |

<br>

## 💻 Command Guide (Usage Examples)

All commands require **OP Level 4**.

### 1. Set Custom Duration (`set`)
Define exactly how many real-world minutes a full Minecraft day (Day + Night) should take.

*   **Set day to 1 hour (60 minutes):**
    `/extendedtime set 60`

*   **Set day to 24 hours (1440 minutes):**
    `/extendedtime set 1440`

### 2. Use Presets (`preset`)
Quickly apply pre-configured time settings.

*   **Real Life (24 Hours):**
    `/extendedtime preset real_life`

*   **Long Day (1 Hour):**
    `/extendedtime preset long_day`

*   **Half Day (12 Hours):**
    `/extendedtime preset half_day`

*   **Vanilla Default (20 Minutes):**
    `/extendedtime preset minecraft`

### 3. Real-Time Synchronization (`sync_realtime`)
This powerful command forces the cycle to **24 hours** and aligns the in-game sun with the server's system clock.

*   **Sync now:**
    `/extendedtime sync_realtime`
    *(If it is 14:00 IRL, the game time will jump to afternoon instantly).*

### 4. Reset (`reset`)
Disable the mod and return to standard vanilla behavior.
*   `/extendedtime reset`

<br>

## 📂 Configuration File

The configuration is saved automatically to `config/extended_time.json`. You can edit it manually or use in-game commands.

```json
{
  "day_duration_minutes": 1440.0
}
```

<div align="center">
  <br>
  <p>A huge thank you to <strong><a href="https://mcreahub.pages.dev/">MCreaHub</a></strong> for facilitating the project setup.</p>
</div>