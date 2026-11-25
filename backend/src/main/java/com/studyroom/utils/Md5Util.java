package com.studyroom.utils;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * MD5加密工具类
 * 用于对用户密码进行MD5加密处理
 */
public class Md5Util {

    /**
     * 对字符串进行MD5加密
     * @param text 待加密的明文字符串
     * @return 加密后的MD5字符串（32位小写）
     */
    public static String md5(String text) {
        return DigestUtils.md5Hex(text);
    }

    /**
     * 验证MD5加密后的字符串是否与原文匹配
     * @param text 待验证的明文字符串
     * @param md5Text 已加密的MD5字符串
     * @return 匹配返回true，否则返回false
     */
    public static boolean verify(String text, String md5Text) {
        return md5(text).equalsIgnoreCase(md5Text);
    }
}
