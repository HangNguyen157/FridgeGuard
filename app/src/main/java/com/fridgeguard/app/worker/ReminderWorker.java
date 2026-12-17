package com.fridgeguard.app.worker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;
import com.fridgeguard.app.utils.DateUtils;
import com.fridgeguard.app.utils.ReminderManager;

import java.util.Calendar;
import java.util.List;

public class ReminderWorker extends Worker {

    public static final String CHANNEL_ID =
            "expiry_reminder";

    public static final int NOTIFICATION_ID = 1001;

    public ReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {

        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        Context context = getApplicationContext();

        SessionManager session =
                new SessionManager(context);

        long userId = session.getCurrentUserId();

        if (userId <= 0
                || !ReminderManager.isEnabled(context)) {

            return Result.success();
        }

        Calendar now = Calendar.getInstance();

        int currentMinutes =
                now.get(Calendar.HOUR_OF_DAY) * 60
                        + now.get(Calendar.MINUTE);

        int reminderMinutes =
                ReminderManager.getHour(context) * 60
                        + ReminderManager.getMinute(context);

        if (currentMinutes < reminderMinutes) {
            return Result.success();
        }

        try {

            ProductDAO productDAO =
                    new ProductDAO(context);

            List<Product> products =
                    productDAO.getActiveProducts(userId);

            int expired = 0;
            int expiringSoon = 0;

            for (Product product : products) {

                long daysLeft = DateUtils.daysLeft(
                        product.getExpireDate()
                );

                if (daysLeft < 0) {

                    expired++;

                } else if (daysLeft <=
                        ReminderManager.EXPIRY_THRESHOLD) {

                    expiringSoon++;
                }
            }

            if (expired == 0 && expiringSoon == 0) {
                return Result.success();
            }

            synchronized (ReminderManager.class) {

                if (isStopped()
                        || session.getCurrentUserId() != userId
                        || !ReminderManager.isEnabled(context)) {

                    return Result.success();
                }

                SharedPreferences preferences =
                        context.getSharedPreferences(
                                "fridgeguard_notification",
                                Context.MODE_PRIVATE
                        );

                String key = "last_notification_" + userId;

                String today = DateUtils.today();

                if (today.equals(
                        preferences.getString(key, ""))) {

                    return Result.success();
                }

                createNotificationChannel(context);

                NotificationManagerCompat manager =
                        NotificationManagerCompat.from(context);

                if (!manager.areNotificationsEnabled()) {
                    return Result.success();
                }

                NotificationManager systemManager =
                        context.getSystemService(
                                NotificationManager.class
                        );

                NotificationChannel channel =
                        systemManager.getNotificationChannel(
                                CHANNEL_ID
                        );

                if (channel != null
                        && channel.getImportance()
                        == NotificationManager.IMPORTANCE_NONE) {

                    return Result.success();
                }

                String message =
                        expiringSoon + " thực phẩm sắp hết hạn, "
                                + expired + " thực phẩm đã quá hạn.";

                Intent intent = new Intent(
                        context,
                        WelcomeActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                PendingIntent pendingIntent =
                        PendingIntent.getActivity(
                                context,
                                1001,
                                intent,
                                PendingIntent.FLAG_UPDATE_CURRENT
                                        | PendingIntent.FLAG_IMMUTABLE
                        );

                NotificationCompat.Builder builder =
                        new NotificationCompat.Builder(
                                context,
                                CHANNEL_ID
                        )
                                .setSmallIcon(
                                        android.R.drawable.ic_dialog_info
                                )
                                .setContentTitle(
                                        "FridgeGuard - Nhắc hạn sử dụng"
                                )
                                .setContentText(message)
                                .setStyle(
                                        new NotificationCompat.BigTextStyle()
                                                .bigText(message)
                                )
                                .setPriority(
                                        NotificationCompat.PRIORITY_DEFAULT
                                )
                                .setVisibility(
                                        NotificationCompat.VISIBILITY_PRIVATE
                                )
                                .setContentIntent(pendingIntent)
                                .setAutoCancel(true);

                if (android.os.Build.VERSION.SDK_INT >= 33
                        && androidx.core.content.ContextCompat
                        .checkSelfPermission(
                                context,
                                android.Manifest.permission.POST_NOTIFICATIONS
                        ) != android.content.pm.PackageManager
                        .PERMISSION_GRANTED) {

                    return Result.success();
                }

                manager.notify(
                        NOTIFICATION_ID,
                        builder.build()
                );

                preferences.edit()
                        .putString(key, today)
                        .apply();
            }

            return Result.success();

        } catch (SecurityException e) {

            return Result.success();

        } catch (Exception e) {

            return Result.retry();
        }
    }

    public static void createNotificationChannel(
            Context context) {

        NotificationChannel channel =
                new NotificationChannel(
                        CHANNEL_ID,
                        "Nhắc hạn sử dụng",
                        NotificationManager.IMPORTANCE_DEFAULT
                );

        channel.setDescription(
                "Thông báo thực phẩm sắp hết hạn và quá hạn"
        );

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        manager.createNotificationChannel(channel);
    }
}