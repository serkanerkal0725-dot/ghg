package com.benim.parkbul

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/**
 * Telefon yeniden başlatıldığında (ya da uygulama güncellendiğinde), eğer
 * "Otomatik Algılama" açık bırakılmışsa takip servisini kendiliğinden başlatır.
 * Bu olmadan, telefon kapatılıp açıldığında kullanıcı anahtarı elle kapatıp
 * açmadan araç hareketi/yolculuk algılanmıyordu.
 */
class AcilisAlicisi : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON" &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        if (!Depo.otomatikAlgilamaAcikMi(context)) return

        val servisIntent = Intent(context, TakipServisi::class.java)
        servisIntent.action = TakipServisi.AKSIYON_BASLAT
        try {
            ContextCompat.startForegroundService(context, servisIntent)
        } catch (_: Exception) {
            // Bazı cihazlarda açılış sonrası foreground servis başlatma kısıtlı olabilir;
            // bu durumda kullanıcı uygulamayı açtığında onResume() servisi zaten tazeleyecek.
        }
    }
}
