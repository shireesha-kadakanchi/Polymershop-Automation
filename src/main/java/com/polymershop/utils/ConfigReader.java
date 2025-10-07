//package com.polymershop.utils;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.util.Properties;
//public class ConfigReader {
//private Properties properties;
//private static ConfigReader configReader;
//
//private ConfigReader() {
//    properties = new Properties();
//    try {
//        FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
//        properties.load(fis);
//        fis.close();
//    } catch (IOException e) {
//        e.printStackTrace();
//        throw new RuntimeException("Failed to load config.properties file");
//    }
//}
//
//public static synchronized ConfigReader getInstance() {
//    if (configReader == null) {
//        configReader = new ConfigReader();
//    }
//    return configReader;
//}
//
//public String getProperty(String key) {
//    String value = properties.getProperty(key);
//    if (value == null) {
//        throw new RuntimeException("Property " + key + " not found in config.properties file");
//    }
//    return value;
//}
//
//public String getProperty(String key, String defaultValue) {
//    return properties.getProperty(key, defaultValue);
//}
//
//public boolean getBooleanProperty(String key) {
//    String value = getProperty(key);
//    return Boolean.parseBoolean(value);
//}
//
//public int getIntProperty(String key) {
//    String value = getProperty(key);
//    try {
//        return Integer.parseInt(value);
//    } catch (NumberFormatException e) {
//        throw new RuntimeException("Property " + key + " is not a valid integer");
//    }
//}
//
//public long getLongProperty(String key) {
//    String value = getProperty(key);
//    try {
//        return Long.parseLong(value);
//    } catch (NumberFormatException e) {
//        throw new RuntimeException("Property " + key + " is not a valid long");
//    }
//}
//}


package com.polymershop.utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static Properties prop = new Properties();

    static {
        try {
            // Load config.properties from test/resources folder (classpath)
            InputStream input = ConfigReader.class.getClassLoader()
                    .getResourceAsStream("config.properties");

            if (input == null) {
                throw new RuntimeException("config.properties not found in src/test/resources!");
            }

            prop.load(input);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load config.properties file.");
        }
    }

    public static String getProperty(String key) {
        return prop.getProperty(key);
    }
}
