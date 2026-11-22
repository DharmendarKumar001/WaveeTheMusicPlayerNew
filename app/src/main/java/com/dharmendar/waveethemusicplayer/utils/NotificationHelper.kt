package com.dharmendar.waveethemusicplayer.utils
//
//import android.app.NotificationChannel
//import android.app.NotificationManager
//import android.content.Context
//import android.os.Build
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.PlayArrow
//import androidx.core.app.NotificationCompat
//import androidx.media3.session.MediaStyleNotificationHelper
//import com.dharmendar.waveethemusicplayer.R
//
//object NotificationHelper {
//    const val CHANNEL_ID = "exoplayer_notification_channel"
//    const val CHANNEL_NAME = "Media Session"
//
//    fun createNotificationChannel(context: Context) {
//        // Create the NotificationChannel, but only on API 26+ because
//        // the NotificationChannel class is not in the Support Library.
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
////            val name = context.getString(R.string.channel_name)
////            val descriptionText = context.getString(R.string.channel_description)
//            val importance = NotificationManager.IMPORTANCE_DEFAULT
//            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance)
//            // Register the channel with the system.
//            val notificationManager: NotificationManager =
//                context.getSystemService(NotificationManager::class.java) as NotificationManager
//            notificationManager.createNotificationChannel(channel)
//        }
//    }
//
//    fun showMediaControlNotification(context:Context){
//        var notification = NotificationCompat.Builder(context, CHANNEL_ID)
//// Show controls on lock screen even when user hides sensitive content.
//            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
////            .setSmallIcon(R.drawable.ic_stat_player)
//            .setSmallIcon(R.drawable.play_icon)
//            .addAction(R.drawable.ic_skip_previous, "Previous", prevPendingIntent) // #0
//            .addAction(R.drawable.ic_pause, "Pause", pausePendingIntent) // #1
//            .addAction(R.drawable.ic_skip_next, "Next", nextPendingIntent) // #2
//// Apply the media style template
//            .setStyle(MediaStyleNotificationHelper.MediaStyle(mediaSession)
//                .setShowActionsInCompactView(1 /* #1: pause button */))
//            .setContentTitle("Wonderful music")
//            .setContentText("My Awesome Band")
//            .setLargeIcon(albumArtBitmap)
//            .build()
//    }
//}