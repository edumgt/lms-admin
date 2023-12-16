package com.khsmart.kr;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.UUID;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StorageServcie {

    @Value("C:\\tom99\\kheng\\admin\\")
    public String uploadPath;

    public String fullPath;
    public String fname;

    public KhqsVo upload(MultipartFile file) throws IOException {

        UUID a = UUID.randomUUID();
        fname = a + ".jpg";
        this.fullPath = uploadPath + a + ".jpg";
        File file1 = new File(fullPath);
        file.transferTo(file1);

        KhqsVo kvo = new KhqsVo();
        
        kvo.setPath(fullPath);
        kvo.setFname(fname);
        kvo.setSize(file.getSize());
        
        return kvo;
    }

    public byte[] bytes(String path, String id) throws IOException {
        return Files.readAllBytes(
                new File(fullPath).toPath());
    }

    public void to(String path, String id, OutputStream out) throws IOException {
        IOUtils.copy(new ByteArrayInputStream(bytes(path, id)), out);
    }
}