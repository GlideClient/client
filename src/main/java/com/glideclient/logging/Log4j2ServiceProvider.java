package com.glideclient.logging;

import org.apache.logging.log4j.LogManager;
import org.slf4j.ILoggerFactory;
import org.slf4j.IMarkerFactory;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.event.Level;
import org.slf4j.helpers.BasicMarkerFactory;
import org.slf4j.helpers.LegacyAbstractLogger;
import org.slf4j.helpers.MessageFormatter;
import org.slf4j.helpers.NOPMDCAdapter;
import org.slf4j.spi.MDCAdapter;
import org.slf4j.spi.SLF4JServiceProvider;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class Log4j2ServiceProvider implements SLF4JServiceProvider {

    private final ConcurrentMap<String, Logger> loggers = new ConcurrentHashMap<>();
    private final ILoggerFactory loggerFactory = name ->
            loggers.computeIfAbsent(name, Log4j2LoggerAdapter::new);
    private final IMarkerFactory markerFactory = new BasicMarkerFactory();
    private final MDCAdapter mdcAdapter = new NOPMDCAdapter();

    @Override
    public ILoggerFactory getLoggerFactory() {
        return loggerFactory;
    }

    @Override
    public IMarkerFactory getMarkerFactory() {
        return markerFactory;
    }

    @Override
    public MDCAdapter getMDCAdapter() {
        return mdcAdapter;
    }

    @Override
    public String getRequestedApiVersion() {
        return "2.0.99";
    }

    @Override
    public void initialize() {
        // Nothing to initialize
    }

    private static final class Log4j2LoggerAdapter extends LegacyAbstractLogger {

        private static final long serialVersionUID = 1L;
        private final transient org.apache.logging.log4j.Logger delegate;

        Log4j2LoggerAdapter(String name) {
            this.name = name;
            this.delegate = LogManager.getLogger(name);
        }

        @Override
        public boolean isTraceEnabled() {
            return delegate.isTraceEnabled();
        }

        @Override
        public boolean isDebugEnabled() {
            return delegate.isDebugEnabled();
        }

        @Override
        public boolean isInfoEnabled() {
            return delegate.isInfoEnabled();
        }

        @Override
        public boolean isWarnEnabled() {
            return delegate.isWarnEnabled();
        }

        @Override
        public boolean isErrorEnabled() {
            return delegate.isErrorEnabled();
        }

        @Override
        protected String getFullyQualifiedCallerName() {
            return Log4j2LoggerAdapter.class.getName();
        }

        @Override
        protected void handleNormalizedLoggingCall(
                Level level, Marker marker, String messagePattern, Object[] arguments, Throwable throwable) {
            String msg = (arguments != null && arguments.length > 0)
                    ? MessageFormatter.basicArrayFormat(messagePattern, arguments)
                    : messagePattern;

            switch (level) {
                case TRACE:
                    if (throwable != null) delegate.trace(msg, throwable);
                    else delegate.trace(msg);
                    break;
                case DEBUG:
                    if (throwable != null) delegate.debug(msg, throwable);
                    else delegate.debug(msg);
                    break;
                case INFO:
                    if (throwable != null) delegate.info(msg, throwable);
                    else delegate.info(msg);
                    break;
                case WARN:
                    if (throwable != null) delegate.warn(msg, throwable);
                    else delegate.warn(msg);
                    break;
                case ERROR:
                    if (throwable != null) delegate.error(msg, throwable);
                    else delegate.error(msg);
                    break;
            }
        }
    }
}
