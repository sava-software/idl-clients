package software.sava.idl.clients.tokensxyz.rest.request;

import java.util.Map;

/// Writes the flat objects a judgement request is made of.
final class TokensXyzJsonWriter {

  /// `"name":value` for each entry, separated by commas. A number or boolean is written as is, anything else as a string.
  static void appendMembers(final StringBuilder json, final Map<String, ?> members) {
    var separator = "";
    for (final var member : members.entrySet()) {
      json.append(separator).append('"').append(member.getKey()).append("\":");
      final var value = member.getValue();
      if (value instanceof Number || value instanceof Boolean) {
        json.append(value);
      } else {
        appendString(json, value.toString());
      }
      separator = ",";
    }
  }

  private static void appendString(final StringBuilder json, final String value) {
    json.append('"');
    for (int i = 0, length = value.length(); i < length; ++i) {
      final char c = value.charAt(i);
      if (c == '"' || c == '\\') {
        json.append('\\').append(c);
      } else if (c < 0x20) {
        json.append(String.format("\\u%04x", (int) c));
      } else {
        json.append(c);
      }
    }
    json.append('"');
  }

  private TokensXyzJsonWriter() {
  }
}
