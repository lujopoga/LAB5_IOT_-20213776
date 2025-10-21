package pe.pucp.lab5_iot;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class NotificacionHelper {

    private Context context;
    private static final String CHANNEL_ID_ALTA = "canal_alta";
    private static final String CHANNEL_ID_MEDIA = "canal_media";
    private static final String CHANNEL_ID_BAJA = "canal_baja";

    public NotificacionHelper(Context context) {
        this.context = context;
        crearCanalesNotificacion();
    }


    private void crearCanalesNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);


            NotificationChannel channelAlta = new NotificationChannel(
                    CHANNEL_ID_ALTA,
                    "Servicios de Alta Importancia",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channelAlta.setDescription("Notificaciones para servicios de alta importancia");
            notificationManager.createNotificationChannel(channelAlta);


            NotificationChannel channelMedia = new NotificationChannel(
                    CHANNEL_ID_MEDIA,
                    "Servicios de Media Importancia",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channelMedia.setDescription("Notificaciones para servicios de media importancia");
            notificationManager.createNotificationChannel(channelMedia);


            NotificationChannel channelBaja = new NotificationChannel(
                    CHANNEL_ID_BAJA,
                    "Servicios de Baja Importancia",
                    NotificationManager.IMPORTANCE_LOW
            );
            channelBaja.setDescription("Notificaciones para servicios de baja importancia");
            notificationManager.createNotificationChannel(channelBaja);
        }
    }



    public void programarNotificacion(Servicio servicio) {

        long tiempoNotificacion = servicio.getFechaVencimiento() - (24 * 60 * 60 * 1000);

        if (tiempoNotificacion <= System.currentTimeMillis()) {
            return;
        }


        Intent intent = new Intent(context, NotificacionReceiver.class);
        intent.putExtra("SERVICIO_NOMBRE", servicio.getNombre());
        intent.putExtra("SERVICIO_MONTO", servicio.getMonto());
        intent.putExtra("IMPORTANCIA", servicio.getImportancia());
        intent.putExtra("NOTIFICACION_ID", servicio.getId().hashCode());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                servicio.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );


        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    programarAlarmaExacta(alarmManager, tiempoNotificacion, pendingIntent);
                }
            } else {

                programarAlarmaExacta(alarmManager, tiempoNotificacion, pendingIntent);
            }
        }
    }

    private void programarAlarmaExacta(AlarmManager alarmManager, long tiempo, PendingIntent pendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    tiempo,
                    pendingIntent
            );
        } else {
            alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    tiempo,
                    pendingIntent
            );
        }
    }


    public void cancelarNotificacion(String servicioId) {
        Intent intent = new Intent(context, NotificacionReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                servicioId.hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }
            pendingIntent.cancel();
        }
    }
}