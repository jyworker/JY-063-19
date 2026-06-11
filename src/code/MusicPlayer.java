package code;

import javax.sound.sampled.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class MusicPlayer implements Runnable {
    File file;
    volatile Thread thread;
    volatile boolean running = false;
    boolean loopStart;      //是否循环播放
    /**图片路径*/
    String path = System.getProperty("user.dir") + File.separator + "src" + File.separator + "resource" + File.separator;

    //导入文件
    public MusicPlayer(String fileName, boolean loopStart) throws FileNotFoundException, UnsupportedEncodingException {
        this.loopStart = loopStart;
        System.out.println();
        file = new File(java.net.URLDecoder.decode(path + "music/" + fileName, "utf-8"));

        //如果文件不存在
        if (!file.exists()) {
            throw new FileNotFoundException(fileName + "未找到");
        }
    }

    //播放音乐
    public void run() {
        byte[] auBuffer = new byte[1024 * 128];       //创建128K缓冲区
        do {
            AudioInputStream audioInputStream = null;       //创建音频输入流对象
            SourceDataLine auline = null;       //混频器源数据行

            try {
                audioInputStream = AudioSystem.getAudioInputStream(file);       //从音乐文件中获取音频输入流
                AudioFormat format = audioInputStream.getFormat();      //获取音频格式
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);        //按照源数据行类型和指定音频格式创建数据行对象
                auline = (SourceDataLine) AudioSystem.getLine(info);     //利用音频系统类获得与指定Line.Info对象中的描述匹配的行对象
                auline.open(format);        //按照指定格式打开源数据行
                auline.start();     //源数据行开启读写活动

                int byteCount = 0;      //记录音频输入流读出的字节数

                //如果还有读取的数值且线程未被中断
                while (running && !Thread.currentThread().isInterrupted() && byteCount != -1) {
                    byteCount = audioInputStream.read(auBuffer, 0, auBuffer.length);      //从音频数据流中读出128K的数据

                    //如果读出有效数据
                    if (byteCount >= 0) {
                        auline.write(auBuffer, 0, byteCount);     //将有效数据写入数据行中
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (UnsupportedAudioFileException e) {
                e.printStackTrace();
            } catch (LineUnavailableException e) {
                e.printStackTrace();
            } finally {
                if (auline != null) {
                    auline.drain();     //清空数据行
                    auline.close();     //关闭数据行
                }
                if (audioInputStream != null) {
                    try {
                        audioInputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } while (running && !Thread.currentThread().isInterrupted() && loopStart);      //是否循环播放
    }

    //播放线程
    public void play() {
        stop();
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
            try {
                thread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            thread = null;
        }
    }
}