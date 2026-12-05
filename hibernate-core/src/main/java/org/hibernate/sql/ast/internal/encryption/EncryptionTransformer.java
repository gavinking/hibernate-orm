package org.hibernate.sql.ast.internal.encryption;

import org.hibernate.dialect.encryption.spi.EncryptionSupport;
import org.hibernate.metamodel.mapping.ColumnValueTransformer;
import org.hibernate.metamodel.mapping.JdbcMapping;
import org.hibernate.query.sqm.produce.function.internal.PatternRenderer;
import org.hibernate.sql.ast.spi.query.expression.ColumnReference;
import org.hibernate.sql.ast.spi.query.expression.Expression;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.spi.TypeConfiguration;

/// Encrypts the values of an [@Encrypted][org.hibernate.annotations.Encrypted]
/// column using the native encryption functions of the database.
public final class EncryptionTransformer implements ColumnValueTransformer {
	private final PatternRenderer encrypt;
	private final PatternRenderer decrypt;
	private final EncryptionKey key;
	private final JdbcMapping keyType;
	private final boolean binaryKey;

	/// @param binary whether the plaintext is binary, rather than character, data
	public EncryptionTransformer(
			EncryptionSupport support, EncryptionKey key, boolean binary, TypeConfiguration types) {
		this.encrypt = new PatternRenderer( support.encryptPattern( binary ) );
		this.decrypt = new PatternRenderer( support.decryptPattern( binary ) );
		this.key = key;
		this.binaryKey = support.binaryKey();
		final var registry = types.getBasicTypeRegistry();
		if ( binaryKey ) {
			this.keyType = registry.resolve( StandardBasicTypes.BINARY );
		}
		else {
			this.keyType = registry.resolve( StandardBasicTypes.STRING );
		}
	}

	@Override
	public Expression read(ColumnReference column) {
		return new EncryptedExpression( column, decrypt, this );
	}

	@Override
	public Expression write(Expression value) {
		return new EncryptedExpression( value, encrypt, this );
	}

	/// A new parameter for the key, for each occurrence in a statement
	EncryptionKeyParameter keyParameter() {
		return new EncryptionKeyParameter( keyType, key, binaryKey );
	}
}
