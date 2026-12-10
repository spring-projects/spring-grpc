/*
 * Copyright and licensing information for this source code can be found in the NOTICE and
 * LICENSE files in the root directory of this repository.
 */

package org.springframework.grpc.server.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import org.springframework.grpc.internal.GrpcHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import io.grpc.Attributes;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;

/**
 * Extracts the HTTP Basic authentication credentials from the gRPC request headers. If
 * the 'Authorization' header is present and starts with 'Basic ', the username and
 * password are extracted from the Base64-encoded header value and returned as a
 * {@link UsernamePasswordAuthenticationToken}. If the header is not present or does not
 * start with 'Basic ', this method returns null.
 *
 * @author Dave Syer
 * @author Andrey Litvitski
 */
public class HttpBasicAuthenticationExtractor implements GrpcAuthenticationExtractor {

	@Override
	public @Nullable Authentication extract(Metadata headers, Attributes attributes, MethodDescriptor<?, ?> method) {
		String auth = headers.get(GrpcHeaders.AUTHORIZATION_KEY);
		if (auth == null) {
			return null;
		}
		if (!auth.toLowerCase(Locale.ROOT).startsWith("basic ")) {
			return null;
		}
		auth = auth.substring("basic ".length());
		return extract(auth);
	}

	private Authentication extract(String auth) {
		String decoded;
		try {
			decoded = new String(Base64.getDecoder().decode(auth), StandardCharsets.UTF_8);
		}
		catch (IllegalArgumentException ex) {
			throw new BadCredentialsException("not authenticated");
		}
		int colon = decoded.indexOf(':');
		if (colon == -1) {
			throw new BadCredentialsException("not authenticated");
		}
		return new UsernamePasswordAuthenticationToken(decoded.substring(0, colon), decoded.substring(colon + 1));
	}

}
