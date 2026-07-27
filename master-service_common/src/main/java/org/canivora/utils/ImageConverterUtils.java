package org.canivora.utils;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.model.PutObjectRequest;
import org.canivora.constant.MasterConstants;
import org.canivora.enums.Error;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.CustomGlobalException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;
@Component
public class ImageConverterUtils {
    public static File convertMultiPartToFile(MultipartFile file) throws IOException {
        if (file.isEmpty()){
            throw new NoRecordsFoundException();
        }
        File convFile = new File(Objects.requireNonNull(file.getOriginalFilename()));
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(file.getBytes());
        fos.close();
        return convFile;
    }
    public static void uploadFileTos3bucket(String fileName, File file, String bucketName, AmazonS3Config amazonS3Config) {
        try {
            if (!file.isFile()){
                throw new NoRecordsFoundException();
            }
            amazonS3Config.getAmazonS3Instance().putObject(new PutObjectRequest(bucketName, fileName, file));
        }catch(AmazonServiceException ignored) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), MasterConstants.UPDATED_ADMIN_BANNER_FAILED_MSG);
        }
    }
}
