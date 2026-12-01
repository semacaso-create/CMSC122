package manager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class ImageManager {
    private static final Map<String, BufferedImage> cache = new HashMap<>();

    public static BufferedImage getImage(String FileName){
        String filePath = FileName;

        if(cache.containsKey(filePath)){
            return cache.get(filePath);
        }

        try{
            BufferedImage image = loadBufferedImage(filePath);

            if(image != null){
                cache.put(filePath, image);
                return image;
            } else{
                System.out.println("[Image Error]: Image File Not Found");
            }
        } catch(Exception e){
            System.out.println("[Image Error]: Could Not Load Image");
        }

        return null;
    }

    public static void clearCache(){
        cache.clear();
    }

    public static BufferedImage loadBufferedImage(String filePath) throws IOException{
        File file = new File(filePath);
        if(file.exists()){
            return ImageIO.read(file);
        }else{
            URL resource = ImageManager.class.getClassLoader().getResource(filePath);
            if(resource != null){
                return ImageIO.read(resource);
            }
        }
        return null;
    }
}
