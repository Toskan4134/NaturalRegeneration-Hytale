package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.schema.SchemaContext;
import com.hypixel.hytale.codec.schema.config.Schema;
import org.bson.BsonValue;

/**
 * Passes a JSON value through untouched, for keys whose type changed between versions.
 */
final class RawBsonCodec implements Codec<BsonValue> {

    static final RawBsonCodec INSTANCE = new RawBsonCodec();

    private RawBsonCodec() {
    }

    @Override
    public BsonValue decode(BsonValue value, ExtraInfo info) {
        return value;
    }

    @Override
    public BsonValue encode(BsonValue value, ExtraInfo info) {
        return value;
    }

    @Override
    public Schema toSchema(SchemaContext context) {
        return new Schema();
    }
}
