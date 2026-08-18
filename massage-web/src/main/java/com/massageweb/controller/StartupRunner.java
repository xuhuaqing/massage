package com.massageweb.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    @Autowired
    private Server1 service;
    @Value("${massage.SERVICE_IP}")
    public String SERVICE_IP;

    @Value("${massage.TcpService}")
    public int SERVICE_PORT;
    @Override
    public void run(String... args) throws Exception {
        new Thread(() -> service.startService(SERVICE_IP, SERVICE_PORT), "tcp-server").start();
    }

}