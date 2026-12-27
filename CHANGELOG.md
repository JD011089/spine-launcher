# What's New in Spine Launcher v2.4.7

- **Reliable Live Notification Badges:** Fixed an issue where unread badges could stop appearing on app icons after an update or launcher restart. Spine now automatically reconnects to Android's notification service whenever you return to your home screen.
- **Full Support for Grouped & Messaging Notifications:** Badges now reliably count apps that post summary-only notifications (such as Gmail, WhatsApp, Messages, and Discord) as well as rich `MessagingStyle`, `InboxStyle`, lock-screen redacted, and Samsung custom notifications.
- **Live Badge Status & One-Tap Reconnect in Settings:** Under **Settings → Icons & Badges**, Spine now displays how many active notifications and apps it is tracking—and gives you a one-tap **Reconnect Notification Service** button if Android ever unbinds the listener in the background.
