import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static java.awt.SystemColor.text;

public class Main {

    public static BlockingQueue<String> queue1 = new ArrayBlockingQueue<>(100);
    public static BlockingQueue<String> queue2 = new ArrayBlockingQueue<>(100);
    public static BlockingQueue<String> queue3 = new ArrayBlockingQueue<>(100);

    public static volatile String maxAText = "";
    public static volatile String maxBText = "";
    public static volatile String maxCText = "";

    public static volatile int maxACount = 0;
    public static volatile int maxBCount = 0;
    public static volatile int maxCCount = 0;

    public static void main(String[] args) throws InterruptedException {

        Thread createText = new Thread(() -> {
            for (int i = 0; i < 10_000; i++) {
                try {
                    String text = generateText("abc", 100_000);
                    queue1.put(text);
                    queue2.put(text);
                    queue3.put(text);
                } catch (InterruptedException e) {
                    return;
                }
            }

            try {
                queue1.put("END");
                queue2.put("END");
                queue3.put("END");
            } catch (InterruptedException e) {
                return;
            }
        });


        createText.start();

        Thread findA = new Thread(() -> {
            try {
                while (true) {
                    String text = queue1.take();
                    if (text.equals("END")) break;
                    int count = countChar(text, 'a');
                    if (count > maxACount) {
                        maxACount = count;
                        maxAText = text;
                    }
                }
            } catch (InterruptedException e) {
                return;
            }
        });

        Thread findB = new Thread(() -> {
            try {
                while (true) {
                    String text = queue2.take();
                    if (text.equals("END")) break;
                    int count = countChar(text, 'b');
                    if (count > maxBCount) {
                        maxBCount = count;
                        maxBText = text;
                    }
                }
            } catch (InterruptedException e) {
                return;
            }
        });

        Thread findC = new Thread(() -> {
            try {
                while (true) {
                    String text = queue3.take();
                    if (text.equals("END")) break;
                    int count = countChar(text, 'c');
                    if (count > maxCCount) {
                        maxCCount = count;
                        maxCText = text;
                    }
                }
            } catch (InterruptedException e) {
                return;
            }
        });

        findA.start();
        findB.start();
        findC.start();

        createText.join();
        findA.join();
        findB.join();
        findC.join();

        System.out.println(maxAText);
        System.out.println();
        System.out.println(maxBText);
        System.out.println();
        System.out.println(maxCText);

    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static int countChar(String text, char c) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }

}
