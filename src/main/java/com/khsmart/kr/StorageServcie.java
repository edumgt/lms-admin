package com.khsmart.kr;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import edumgt.common.util.UploadPaths;

/**
 * Editor (wangEditor) image uploads: stored under {upload root}/admin/ and served at /admin/{fname}.
 * Stateless - the previous version kept the file name in fields of this singleton, which mixed up
 * concurrent uploads, and saved to a hard-coded Windows path.
 */
@Service
public class StorageServcie {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    public KhqsVo upload(MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        if (file.isEmpty() || contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("Only image files can be uploaded");
        }
        String ext = extension(file.getOriginalFilename());
        String fname = UUID.randomUUID() + "." + ext;
        File target = new File(UploadPaths.adminDir(), fname);
        file.transferTo(target);

        KhqsVo kvo = new KhqsVo();
        kvo.setPath(target.getAbsolutePath());
        kvo.setFname(fname);
        kvo.setSize(file.getSize());
        return kvo;
    }

    private static String extension(String name) {
        int dot = name == null ? -1 : name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return IMAGE_EXTENSIONS.contains(ext) ? ext : "jpg";
    }
}
