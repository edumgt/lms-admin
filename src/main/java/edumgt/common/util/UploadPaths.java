package edumgt.common.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Root folder for uploaded files (app.upload.root / UPLOAD_ROOT, a Docker volume).
 *
 * It replaces the production Tomcat "webapps" folder the legacy code used to compute from the /khadmin
 * context (or hard-coded C:\tom99\...): files keep their old layout under {root}/admin/... and are served
 * at /admin/** (see WebConfig). Static access because FileUtil is created with "new" in many controllers.
 */
@Component
public class UploadPaths {

    private static volatile String root = new File("uploads").getAbsolutePath() + File.separator;

    public UploadPaths(@Value("${app.upload.root}") String configured) {
        String dir = new File(configured).getAbsolutePath();
        new File(dir, "admin").mkdirs();
        root = dir.endsWith(File.separator) ? dir : dir + File.separator;
    }

    /** Upload root, always ending with a separator (legacy callers append "admin/..."). */
    public static String root() {
        return root;
    }

    /** {root}/admin/ - where editor images, attachments and data/* images live. */
    public static String adminDir() {
        return root + "admin" + File.separator;
    }

    /**
     * Resolves a user-supplied relative name under {root}/admin and refuses anything that escapes it
     * (e.g. "../../etc/passwd").
     */
    public static File resolveAdminFile(String relative) throws IOException {
        Path base = new File(adminDir()).getCanonicalFile().toPath();
        Path target = new File(base.toFile(), relative == null ? "" : relative).getCanonicalFile().toPath();
        if (!target.startsWith(base) || target.equals(base)) {
            throw new IOException("Invalid file path");
        }
        return target.toFile();
    }
}
