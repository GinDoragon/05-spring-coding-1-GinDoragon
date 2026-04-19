package com.example.shortener.services;

import com.example.shortener.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import com.example.shortener.messages.CreateRedirectRequest;

@Service
public class UrlShortenerService {

    @Autowired
    private RedirectionRepo repo;
    @Autowired
    private RandomKeyGen gen;

    @Value("${shortKeySize}")
    private Integer shortKeySize = 3;

    @Value("${adminKeySize}")
    private Integer adminKeySize = 10;

    @Value("${application.domain}")
    private String appDomain = "localhost";

    @Value("${application.protocol}")
    private String protocol = "http";

    @Value("${server.port}")
    private String serverPort;

    @Autowired
    UrlValidator validator;

    public Pair<String, String> shorten(CreateRedirectRequest req) {
        String longUrl = req.getLongUrl();
        String validationError = validator.validateAndGetError(longUrl);
        if (validationError != null) {
            throw new InvalidUrlException(validationError);
        }

        String shortKey = req.getVipKey();
        if (shortKey != null) {
            if (shortKey.isEmpty() || shortKey.contains("/") || shortKey.contains("?") || shortKey.length() >= 3000) {
                throw new InvalidInputException("Invalid vipKey");
            }
        } else {
            shortKey = gen.generateKey(shortKeySize);
        }

        String secretKey = gen.generateKey(adminKeySize);

        Date expirationDate = null;
        Long ttl = req.getTimeToLive();
        if (ttl != null) {
            String unitStr = req.getTimeToLiveUnit();
            TimeUnit unit = TimeUnit.HOURS; // default
            if (unitStr != null) {
                try {
                    unit = TimeUnit.valueOf(unitStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new InvalidInputException("Invalid timeToLiveUnit");
                }
            }
            long ttlMillis = unit.toMillis(ttl);
            if (ttlMillis < 0 || ttlMillis > TimeUnit.HOURS.toMillis(48)) {
                throw new InvalidInputException("TTL must be between 0 and 48 hours");
            }
            expirationDate = new Date(System.currentTimeMillis() + ttlMillis);
        }

        Redirection redirection = new Redirection(longUrl, shortKey, secretKey, expirationDate);
        try {
            repo.save(redirection);
        } catch (DataIntegrityViolationException dive) {
            throw new AlreadyMappedShortKeyException(shortKey, dive);
        }
        return Pair.of(formatShortUrl(shortKey), secretKey);
    }

    private String formatShortUrl(String tail) {
        return protocol + "://" + appDomain + ":" + serverPort + "/" + tail;
    }

    public Redirection resolve(String shortKey) throws RedirectionNotFoundException {
        Optional<Redirection> redirectionO = repo.findByShortKey(shortKey);
        if (redirectionO.isPresent()) {
            Redirection redirection = redirectionO.get();
            if (redirection.getExpirationDate() != null && redirection.getExpirationDate().before(new Date())) {
                repo.delete(redirection);
                throw new RedirectionNotFoundException(shortKey);
            }
            redirection.incrementUsageCount();
            repo.save(redirection);
            return redirection;
        }
        throw new RedirectionNotFoundException(shortKey);
    }

    public Redirection findBySecretKey(String secretKey) {
        Optional<Redirection> redirectionO = repo.findBySecretKey(secretKey);
        if (redirectionO.isPresent()) {
            return redirectionO.get();
        }
        throw new RedirectionNotFoundException(secretKey);
    }

    public void deleteRedirection(String secretKey) {
        repo.delete(findBySecretKey(secretKey));
    }
}
