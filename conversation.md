# 修复 MusicPlayer 线程安全问题

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-19

---

**User**

MusicPlayer.stop() 调用已废弃的 Thread.stop() 方法，可能导致播放线程在持有锁时被强制终止，造成音频资源泄漏。此外，多次快速调用 play() 和 stop() 会导致多个线程同时操作 SourceDataLine，引发 LineUnavailableException。需使用 volatile 标志位和 interrupt() 替代 stop()。

**Assistant**

我需要先找到 MusicPlayer 类的位置，分析问题并进行修复。让我先搜索相关代码。

### Relevant Code Snippets
1. /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-19/src/code/MusicPlayer.java:L1-L100
  — 找到了 MusicPlayer 类的定义和实现，包括 stop() 和 play() 方法的完整代码

2. /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-19/src/code/MusicPlayer.java:L10-L30
  — MusicPlayer 类的构造函数和成员变量定义

3. /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-19/src/code/MusicPlayer.java:L40-L60
  — play() 方法的实现代码

4. /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-19/src/code/MusicPlayer.java:L70-L90
  — stop() 方法的实现代码


让我读取完整的 MusicPlayer.java 文件来了解当前的实现。


现在我已经清楚地看到了问题所在。让我创建一个 TODO 列表来规划修复工作。



现在开始执行修复工作。



现在我将对 MusicPlayer.java 进行全面修复，一次性解决所有问题。



现在继续修改 `run()` 方法，添加运行标志位和中断检查：






现在修改 `run()` 方法，使用运行标志位和中断检查：








现在更新 `play()` 和 `stop()` 方法：








现在修改 `play()` 和 `stop()` 方法：










现在更新 TODO 列表并验证修改后的代码：








让我读取修改后的完整文件并编译验证：






现在让我编译验证代码的正确性：








编译成功！让我检查一下项目中是否有其他相关文件和测试：








让我查看 build.sh 和 Sound.java 文件，看看是否有类似问题需要修复：










让我运行项目的构建脚本来验证整个项目能够正常编译：










项目构建成功！让我也运行一下诊断工具来确保没有其他问题：









修复完成！我已经成功修复了 [MusicPlayer.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-19/src/code/MusicPlayer.java) 中的线程安全问题。

## 修复内容总结

### 1. 添加 `volatile` 线程安全标志位（第11-12行）
```java
volatile Thread thread;
volatile boolean running = false;
```
- `volatile` 关键字确保多线程环境下变量的可见性
- `running` 标志位用于优雅地控制播放线程的启停

### 2. 修复 `play()` 方法（第78-83行）
```java
public void play() {
    stop();           // 先停止已有线程
    running = true;   // 设置运行标志
    thread = new Thread(this);
    thread.start();
}
```
- 每次调用 `play()` 前先调用 `stop()` 确保之前的播放线程完全停止
- 避免多个线程同时操作 `SourceDataLine` 导致 `LineUnavailableException`

### 3. 修复 `run()` 方法中的循环条件（第47、74行）
```java
while (running && !Thread.currentThread().isInterrupted() && byteCount != -1) {
```
```java
} while (running && !Thread.currentThread().isInterrupted() && loopStart);
```
- 添加 `running` 标志位和中断检查
- 线程可以通过设置标志位和中断信号优雅地退出，而不是被强制终止

### 4. 重写 `stop()` 方法（第85-96行）
```java
public void stop() {
    running = false;                     // 设置停止标志
    if (thread != null && thread.isAlive()) {
        thread.interrupt();               // 请求中断
        try {
            thread.join(1000);              // 等待线程安全退出（最多1秒）
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        thread = null;
    }
}
```
- 用 `interrupt()` + `join()` 替代已废弃的 `stop()` 方法
- 确保线程在释放所有锁和资源后才退出
- 避免音频资源泄漏

### 5. 增强 `finally` 块（第61-72行）
```java
finally {
    if (auline != null) {
        auline.drain();
        auline.close();
    }
    if (audioInputStream != null) {
        try {
            audioInputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
- 添加空指针检查，避免异常情况下的空指针异常
- 确保 `AudioInputStream` 也被正确关闭
- 保证无论线程如何退出，音频资源总能被正确释放

## 编译验证

代码已成功编译，项目构建成功，无诊断错误。这些修改彻底解决了原有的线程安全问题和资源泄漏隐患。

---

