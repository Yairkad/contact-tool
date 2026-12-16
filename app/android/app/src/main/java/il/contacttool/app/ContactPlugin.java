package il.contacttool.app;

import android.content.Intent;
import android.net.Uri;
import android.provider.ContactsContract;
import androidx.core.content.FileProvider;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

// שמירת איש קשר (מסך "איש קשר חדש" ממולא, המשתמש מאשר) ושיתוף כרטיס איש קשר
@CapacitorPlugin(name = "Contact")
public class ContactPlugin extends Plugin {

    @PluginMethod
    public void open(PluginCall call) {
        String name = call.getString("name", "");
        String phone = call.getString("phone", "");
        Intent i = new Intent(ContactsContract.Intents.Insert.ACTION);
        i.setType(ContactsContract.RawContacts.CONTENT_TYPE);
        i.putExtra(ContactsContract.Intents.Insert.NAME, name);
        i.putExtra(ContactsContract.Intents.Insert.PHONE, phone);
        i.putExtra(ContactsContract.Intents.Insert.PHONE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);
        i.putExtra("finishActivityOnSaveCompleted", true);
        try {
            getActivity().startActivity(i);
            call.resolve();
        } catch (Exception e) {
            call.reject("לא נמצאה אפליקציית אנשי קשר", e);
        }
    }

    @PluginMethod
    public void share(PluginCall call) {
        String name = call.getString("name", "");
        String phone = call.getString("phone", "");
        String vcf = "BEGIN:VCARD\r\nVERSION:3.0\r\nFN:" + esc(name) + "\r\nN:" + esc(name) + ";;;;\r\nTEL;TYPE=CELL:" + esc(phone) + "\r\nEND:VCARD\r\n";
        try {
            File dir = new File(getContext().getCacheDir(), "vcf");
            dir.mkdirs();
            File f = new File(dir, "contact.vcf");
            try (FileOutputStream out = new FileOutputStream(f)) { out.write(vcf.getBytes(StandardCharsets.UTF_8)); }
            Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", f);
            Intent s = new Intent(Intent.ACTION_SEND);
            s.setType("text/x-vcard");
            s.putExtra(Intent.EXTRA_STREAM, uri);
            s.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getActivity().startActivity(Intent.createChooser(s, "שיתוף איש קשר"));
            call.resolve();
        } catch (Exception e) {
            call.reject("השיתוף נכשל", e);
        }
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace(",", "\\,").replace(";", "\;").replace("\n", " ");
    }
}
