package org.hibernate.sql.ast.internal.encryption;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.metamodel.mapping.JdbcMapping;
import org.hibernate.sql.exec.spi.SessionJdbcParameter;

public class EncryptionKeyParameter extends SessionJdbcParameter {
	private final EncryptionKey key;
	private final boolean binary;

	public EncryptionKeyParameter(JdbcMapping mapping, EncryptionKey key, boolean binary) {
		super( mapping );
		this.key = key;
		this.binary = binary;
	}

	@Override
	public void bindSessionValue(PreparedStatement statement, int position,
			SharedSessionContractImplementor session) throws SQLException {
		// Deliberately bypass BasicBinder, which logs values at TRACE level.
		if ( binary ) {
			statement.setBytes( position, key.bytes() );
		}
		else {
			statement.setString( position, key.text() );
		}
	}
}
