/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.cert.CRL;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Queue;

@Slf4j
public class HttpRequestHandler implements Runnable {

    private final Queue<Socket> requestQueue;
    private final int MAX_QUEUE_SIZE=10;

    private static final String CRLF="\r\n";

    public HttpRequestHandler() {
        //TODO#1 requestQueue를 초기화 합니다. Java에서 Queue의 구현체인 LinkedList를 사용 합니다.
        // FIFO 순서로 client Socket을 보관할 큐
        requestQueue = new LinkedList<>();
    }

    public synchronized void addRequest(Socket client){

        /* TODO#2 queueSize >= MAX_QUEUE_SIZE 대기 합니다.
            즉 queue에 데이터가 소비될 때 까지 client Socket을 Queue에 등록하는 작업을 대기 합니다.
        */
        // 큐가 가득 차 있으면 consumer가 꺼내갈 때까지 wait() (깨어난 뒤에도 조건을 다시 확인하기 위해 while 사용)
        while(requestQueue.size() >= MAX_QUEUE_SIZE){
            try {
                wait();
            } catch (InterruptedException e) {
                // 인터럽트 상태를 복구하고 등록을 포기합니다.
                Thread.currentThread().interrupt();
                return;
            }
        }

        //TODO#3 requestQueue에 client를 추가 합니다.
        requestQueue.add(client);

        //TODO#4 대기하고 있는 Thread를 깨웁니다.
        // getRequest()에서 비어있는 큐 때문에 대기 중인 consumer를 깨웁니다.
        notifyAll();
    }

    public synchronized Socket getRequest(){

        //TODO#5 requestQueue가 비어 있다면 대기 합니다.
        // 꺼낼 client가 없으면 producer가 추가할 때까지 wait()
        while(requestQueue.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        //TODO#6 대기하고 있는 Thread를 깨우고, requestQueue에서 client를 반환 합니다.
        // 큐가 가득 차서 addRequest()에서 대기 중인 producer를 깨운 뒤, 가장 먼저 들어온 client를 꺼냅니다.
        notifyAll();
        return requestQueue.poll();
    }

    @Override
    public void run() {

        while(true) {
            //TODO#7 getRequest()를 호출하여 client를 requestQueue로 부터 얻습니다., requestQueue가 비어있다면 대기 합니다.
            Socket client = getRequest();
            if(Objects.isNull(client)){
                // 인터럽트로 null이 반환되면 처리 Thread를 종료합니다.
                break;
            }

            //TODO#8 다음과 같은 message가 응답되도록 구현 합니다. exercise-step2를 참고하세요
            //<html><body><h1>{threadA}:hello java</h1></body></html>
            //<html><body><h1>{threadB}:hello java</h1></body></html>
            // try-with-resources로 응답 후 socket/stream을 자동으로 닫습니다.
            try(client;
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8))
            ){
                // 요청 메시지(request line + header)를 빈 줄이 나올 때까지 읽습니다.
                StringBuilder requestBuilder = new StringBuilder();
                String line;
                while((line = bufferedReader.readLine()) != null && !line.isEmpty()){
                    requestBuilder.append(line).append(System.lineSeparator());
                }
                log.debug("request:{}", requestBuilder);

                // 현재 Thread 이름(threadA/threadB)을 포함한 응답 body
                String body = String.format("<html><body><h1>%s:hello java</h1></body></html>", Thread.currentThread().getName());
                int contentLength = body.getBytes(StandardCharsets.UTF_8).length;

                // 상태줄 + 헤더 + 빈 줄(CRLF) + body 순서로 HTTP 응답을 작성합니다.
                bufferedWriter.write("HTTP/1.1 200 OK" + CRLF);
                bufferedWriter.write("Content-Type: text/html; charset=UTF-8" + CRLF);
                bufferedWriter.write(String.format("Content-Length: %d", contentLength) + CRLF);
                bufferedWriter.write("Connection: close" + CRLF);
                bufferedWriter.write(CRLF);
                bufferedWriter.write(body);
                bufferedWriter.flush();
            } catch (IOException e) {
                log.error("response error:{}", e.getMessage(), e);
            }
        }
    }
}
