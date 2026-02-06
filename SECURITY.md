# Security Policy

## Reporting Security Issues

If you discover a security vulnerability in the Googol project, please report it responsibly:

1. **Do NOT** open a public GitHub issue
2. **Email the team** with details of the vulnerability
3. **Allow time** for us to address the issue before public disclosure

## Supported Versions

This is an academic project. Security updates are applied to the latest version only.

| Version | Supported          |
| ------- | ------------------ |
| Latest  | :white_check_mark: |
| Older   | :x:                |

## Security Considerations

### RMI Security

**Current Limitations:**
- RMI communication is **not encrypted** by default
- No authentication mechanism for component registration
- Suitable for **trusted network environments only**

**Recommendations for Production:**
- Use SSL/TLS for RMI connections (`javax.rmi.ssl.SslRMIClientSocketFactory`)
- Implement authentication tokens for barrel/downloader registration
- Run components in isolated network segments
- Use firewall rules to restrict RMI registry access

### Configuration Files

**`.property_file` Security:**
- Contains Gateway IP and port configuration
- Currently unencrypted - **do not commit** to version control
- Store in secure location with restricted permissions

```bash
chmod 600 .property_file
```

### API Keys

**Gemini API Key:**
- Store as environment variable, **never hardcode**
- Rotate keys periodically
- Monitor API usage for anomalies

```bash
export GEMINI_API_KEY=your_api_key_here
```

### Known Limitations

1. **No Rate Limiting:** Downloaders can overwhelm target websites
2. **No Input Validation:** URLs and search queries not sanitized
3. **Serialized Indexes:** `.ser` files can be tampered with
4. **WebSocket Security:** No authentication for statistics stream

### Best Practices for Deployment

- [ ] Run each component with **least privilege** user accounts
- [ ] Use **Docker containers** for isolation
- [ ] Implement **logging and monitoring** for suspicious activity
- [ ] Regular **security audits** of dependency vulnerabilities
- [ ] Enable **Java Security Manager** with restrictive policies

### Dependency Security

Check for vulnerabilities regularly:

```bash
mvn dependency-check:check
```

## Incident Response

If a security incident occurs:

1. **Isolate** affected components immediately
2. **Document** the incident with timestamps and affected systems
3. **Notify** team members and course instructors
4. **Remediate** by patching and updating configurations
5. **Review** logs to understand the attack vector

---

**This project is for educational purposes. Production deployment requires significant security hardening.**
