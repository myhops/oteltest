package com.myhops.oteltest;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;

import org.slf4j.Logger; // [OTEL]
import org.slf4j.LoggerFactory; // [OTEL]
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Span; // [OTEL]
import io.opentelemetry.api.trace.SpanKind; // [OTEL]
import io.opentelemetry.instrumentation.annotations.WithSpan; // [OTEL]

@RestController
public class HelloController {
    // private final Tracer tracer;
    private final Meter meter;
    // public static AtomicLong requestCount = new AtomicLong();
    private final LongCounter indexRequestCounter;
    private final LongCounter downstreamRequestCounter;
    private final LongCounter getdownRequestCounter;

    public HelloController() {
        this(GlobalOpenTelemetry.get());
    }

    public HelloController(OpenTelemetry openTelemetry) {
        this.meter = GlobalOpenTelemetry.getMeter(HelloController.class.toString());

        this.indexRequestCounter = this.meter
                .counterBuilder("index_calls")
                .setUnit("request")
                .build();
        this.getdownRequestCounter = this.meter
                .counterBuilder("getdown_calls")
                .setUnit("request")
                .build();
        this.downstreamRequestCounter = this.meter
                .counterBuilder("downstream_calls")
                .setUnit("request")
                .build();
    }

    private static final Logger logger = LoggerFactory.getLogger(HelloController.class);

    @GetMapping("/")
    @WithSpan(kind = SpanKind.SERVER)
    public String index() {
        logger.info("index called");
        this.indexRequestCounter.add(1L);
        return "Hello";
    }

    @GetMapping("/getdown")
    @WithSpan // [OTEL]
    public String getDown() {
        var span = Span.current(); // [OTEL]
        try {
            logger.info("getdown called"); // [OTEL]
            var url = URI.create("http://localhost:8080/downstream").toURL();
            var con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setDoOutput(false);
            con.setDoInput(true);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(con.getInputStream()));
            span.addEvent("http request succeeded"); // [OTEL]
            String inputLine;
            StringBuffer content = new StringBuffer();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();
            getdownRequestCounter.add(1L);
            return "from getdown: " + content.toString();
        } catch (Exception exc) {
            System.out.println(exc.getMessage());
        }

        return "hello from down under";
    }

    @GetMapping("/downstream")
    @WithSpan
    public String downstream() {
        downstreamRequestCounter.add(1L);
        logger.info("downstream called");
        return "hello from down under";
    }

}
