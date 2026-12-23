/*
 * Copyright (c) 2006-2017 DMDirc Developers
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.dmdirc.parser.irc.integration.util;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

import org.junit.rules.ExternalResource;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DockerClientBuilder;

/**
 * Rule that launches a container with a given image, and tears it down on completion.
 */
public class DockerContainerRule extends ExternalResource {

    private static final int START_TIMEOUT_MILLIS = 30_000;

    private final String image;
    private final int port;
    private DockerClient client;
    private String container;
    private String ip;

    /**
     * Creates a new rule.
     *
     * @param image The image to run. Must include a tag.
     * @param port The port that will accept connections once the container is ready.
     */
    public DockerContainerRule(final String image, final int port) {
        this.image = image;
        this.port = port;
    }

    @Override
    protected void before() throws Throwable {
        client = DockerClientBuilder.getInstance().build();
        client.pullImageCmd(image).start().awaitCompletion();
        container = client.createContainerCmd(image).exec().getId();

        try {
            client.startContainerCmd(container).exec();
            ip = client.inspectContainerCmd(container).exec().getNetworkSettings()
                    .getNetworks().values().iterator().next().getIpAddress();
            waitForPort();
        } catch (Throwable ex) {
            // JUnit doesn't call after() if before() fails.
            after();
            throw ex;
        }
    }

    @Override
    protected void after() {
        client.removeContainerCmd(container).withForce(true).withRemoveVolumes(true).exec();
    }

    public String getContainerIpAddress() {
        return ip;
    }

    private void waitForPort() throws IOException, InterruptedException {
        final long deadline = System.currentTimeMillis() + START_TIMEOUT_MILLIS;
        while (true) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(ip, port), 1000);
                return;
            } catch (IOException ex) {
                if (System.currentTimeMillis() > deadline) {
                    throw new IOException("Container didn't start listening on " + port, ex);
                }
                Thread.sleep(250);
            }
        }
    }

}
