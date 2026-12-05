package org.hibernate.sql.ast.internal.encryption;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.hibernate.dialect.encryption.spi.EncryptionSupport.KeyMaterial;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.metamodel.mapping.JdbcMapping;
import org.hibernate.sql.exec.spi.SessionJdbcParameter;

public class EncryptionKeyParameter extends SessionJdbcParameter {
	private final EncryptionKey key;
	private final KeyMaterial material;

	public EncryptionKeyParameter(JdbcMapping mapping, EncryptionKey key, KeyMaterial material) {
		super( mapping );
		this.key = key;
		this.material = material;
	}

	@Override
	public void bindSessionValue(PreparedStatement statement, int position,
			SharedSessionContractImplementor session) throws SQLException {
		// Deliberately bypass BasicBinder, which logs values at TRACE level.
		if ( material == KeyMaterial.BASE64_KEY ) {
			statement.setString( position, key.text() );
		}
		else {
			statement.setBytes( position, key.bytes( material ) );
		}
	}
}
