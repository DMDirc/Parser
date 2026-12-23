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

package com.dmdirc.parser.irc.integration;

import com.dmdirc.parser.common.ChannelJoinRequest;
import com.dmdirc.parser.events.ChannelSelfJoinEvent;
import com.dmdirc.parser.events.ServerReadyEvent;
import com.dmdirc.parser.interfaces.Parser;
import com.dmdirc.parser.irc.IRCParser;
import com.dmdirc.parser.irc.integration.util.DockerContainerRule;

import java.net.URI;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import net.engio.mbassy.listener.Handler;
import net.engio.mbassy.listener.Listener;
import net.engio.mbassy.listener.References;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests that the parser can connect to, and use, a real IRCd.
 */
public class ConnectionTest {

    /** The IRCd may do DNS and ident lookups before letting us connect, so allow plenty of time. */
    private static final int TIMEOUT_SECONDS = 30;

    @Rule
    public final DockerContainerRule containerRule =
            new DockerContainerRule("inspircd/inspircd-docker:4.12.1", 6667);

    private final EventListener listener = new EventListener();
    private Parser parser;

    @Before
    public void setup() {
        parser = new IRCParser(URI.create(
                "irc://" + containerRule.getContainerIpAddress() + ":6667"));
        parser.getCallbackManager().subscribe(listener);
        parser.connect();
    }

    @After
    public void tearDown() {
        parser.disconnect("Test finished");
    }

    @Test
    public void testConnectAndJoinChannel() throws InterruptedException {
        assertTrue("Didn't finish connecting",
                listener.ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));

        parser.joinChannels(new ChannelJoinRequest("#test"));
        assertTrue("Didn't join the channel",
                listener.joined.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertNotNull(parser.getChannel("#test"));
    }

    @Listener(references = References.Strong)
    private static final class EventListener {

        final CountDownLatch ready = new CountDownLatch(1);
        final CountDownLatch joined = new CountDownLatch(1);

        @Handler
        void onReady(final ServerReadyEvent event) {
            ready.countDown();
        }

        @Handler
        void onSelfJoin(final ChannelSelfJoinEvent event) {
            joined.countDown();
        }

    }

}
