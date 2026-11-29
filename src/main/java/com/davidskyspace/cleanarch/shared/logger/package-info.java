/**
 * Logging is handled by SLF4J (Lombok @Slf4j) + the Logback rolling-file
 * appender configured in src/main/resources/logback-spring.xml. No wrapper
 * class is needed; this package exists to keep the layer boundary explicit
 * if a cross-cutting logging abstraction is ever introduced.
 */
package com.davidskyspace.cleanarch.shared.logger;
