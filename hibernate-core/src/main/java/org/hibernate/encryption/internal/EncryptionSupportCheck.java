package org.hibernate.encryption.internal;

import java.sql.SQLException;

import org.hibernate.dialect.encryption.spi.EncryptionSupport;
import org.hibernate.engine.config.spi.ConfigurationService;
import org.hibernate.engine.jdbc.spi.JdbcServices;
import org.hibernate.service.ServiceRegistry;

import static org.hibernate.engine.jdbc.env.JdbcMetadataOnBoot.DISALLOW;
import static org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.jdbcMetadataAccess;

/// Checks the [EncryptionSupport] of the dialect against a connection obtained
/// during bootstrap.
public final class EncryptionSupportCheck {
	private EncryptionSupportCheck() {
	}

	/// Calls [EncryptionSupport#checkConnection], unless access to the database
	/// during bootstrap is disallowed. A failure to obtain a connection, or to
	/// query the database, is ignored.
	public static void check(EncryptionSupport support, ServiceRegistry registry) {
		final var settings = registry.requireService( ConfigurationService.class ).getSettings();
		if ( jdbcMetadataAccess( settings ) != DISALLOW ) {
			final var access = registry.requireService( JdbcServices.class ).getBootstrapJdbcConnectionAccess();
			try {
				final var connection = access.obtainConnection();
				try {
					support.checkConnection( connection );
				}
				finally {
					access.releaseConnection( connection );
				}
			}
			catch (SQLException e) {
				// The database cannot be checked
			}
		}
	}
}
