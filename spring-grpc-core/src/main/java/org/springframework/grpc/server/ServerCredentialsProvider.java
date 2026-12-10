/*
 * Copyright and licensing information for this source code can be found in the NOTICE and
 * LICENSE files in the root directory of this repository.
 */

package org.springframework.grpc.server;

import io.grpc.ServerCredentials;

/**
 * A provider for obtaining server credentials for gRPC server.
 *
 * @author Andrey Litvitski
 */
@FunctionalInterface
public interface ServerCredentialsProvider {

	ServerCredentials getServerCredentials();

}
