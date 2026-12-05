package org.hibernate.sql.ast.internal.encryption;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.annotation.Nullable;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.metamodel.mapping.JdbcMapping;
import org.hibernate.sql.exec.spi.SessionJdbcParameter;

/// Key material bound to a JDBC parameter, as either text or bytes.
public class EncryptionKeyParameter extends SessionJdbcParameter {
	private final @Nullable String text;
	private final @Nullable byte[] bytes;

	EncryptionKeyParameter(JdbcMapping mapping, @Nullable String text, @Nullable byte[] bytes) {
		super( mapping );
		this.text = text;
		this.bytes = bytes;
	}

	@Override
	public void bindSessionValue(PreparedStatement statement, int position,
			SharedSessionContractImplementor session) throws SQLException {
		// Deliberately bypass BasicBinder, which logs values at TRACE level.
		if ( text != null ) {
			statement.setString( position, text );
		}
		else {
			statement.setBytes( position, bytes );
		}
	}
}
