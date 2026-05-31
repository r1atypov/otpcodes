package org.example.service;

import org.example.dao.OtpCodeDao;
import org.example.dao.OtpConfigDao;
import org.example.dao.UserDao;
import org.example.model.OtpConfig;
import org.example.model.User;

import java.util.List;

public class AdminService {

    private final UserDao userDao;
    private final OtpConfigDao otpConfigDao;
    private final OtpCodeDao otpCodeDao;

    public AdminService(UserDao userDao, OtpConfigDao otpConfigDao, OtpCodeDao otpCodeDao) {
        this.userDao = userDao;
        this.otpConfigDao = otpConfigDao;
        this.otpCodeDao = otpCodeDao;
    }

    public OtpConfig getConfig() {
        return otpConfigDao.getSingletonConfig();
    }

    public void updateConfig(int codeLength, int ttlSeconds) {
        otpConfigDao.updateConfig(codeLength, ttlSeconds);
    }

    public List<User> listUsers() {
        return userDao.findAllNonAdmins();
    }

    public void deleteUser(long userId) {
        userDao.deleteById(userId);
    }
}