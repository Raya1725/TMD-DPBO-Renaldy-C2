package view;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.net.URL;

public class ImageLoader {

    public static BufferedImage load(String path){
        try{
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public static Image loadAnimation(String path){
        if(path == null || path.isBlank()){
            System.err.println("Path tidak boleh kosong");
            return null;
        }
        URL resourceUrl = ImageLoader.class.getResource(path);
        if(resourceUrl == null){
            System.err.println("Gagal memuat gambar");
            return null;
        }
        return new ImageIcon().getImage();
    }
}
