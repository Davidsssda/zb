package com.reinsurance.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;

import org.apache.commons.io.IOUtils;

import com.jd.lightning.common.utils.file.FileUtils;

public class ReFileUtils extends FileUtils{

	/**默认读写缓存大小(10MB)*/
	public static final int DEFAULT_BUFFER_SIZE = 1024 * 1024 * 10;
	
	/**
     * 输出指定文件的byte数组
     * 
     * @param filePath 文件路径
     * @param os 输出流
     * @return
     */
    public static void writeBytes(String filePath, OutputStream os, int bufferSize) throws IOException{
        FileInputStream fis = null;
        try{
            File file = new File(filePath);
            if (!file.exists()){
                throw new FileNotFoundException(filePath);
            }
            fis = new FileInputStream(file);
            byte[] b = new byte[bufferSize];
            int length;
            while ((length = fis.read(b)) > 0){
                os.write(b, 0, length);
            }
        } catch (IOException e) {
            throw e;
        } finally {
            IOUtils.close(os);
            IOUtils.close(fis);
        }
    }
}
