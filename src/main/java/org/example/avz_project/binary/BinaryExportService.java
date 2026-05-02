package org.example.avz_project.binary;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.model.MalwareSignature;
import org.example.avz_project.service.SigningService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BinaryExportService {

    private final SigningService signingService;

    @Value("${binary.manifest-magic}")
    private String manifestMagic;

    @Value("${binary.data-magic}")
    private String dataMagic;

    private static final int FORMAT_VERSION = 1;

    private record EntryMetadata(MalwareSignature signature, long dataOffset, long dataLength) {}

    public byte[][] createBinaryPackage(List<MalwareSignature> signatures, int exportType, long sinceEpochMillis) {
        try {
            byte[] dataBin;
            List<EntryMetadata> metadataList = new ArrayList<>();

            try (BinaryWriter dataWriter = new BinaryWriter()) {
                dataWriter.writeString(dataMagic);
                dataWriter.writeUInt16(FORMAT_VERSION);
                dataWriter.writeUInt32(signatures.size());

                int headerSize = dataWriter.size();

                for (MalwareSignature sig : signatures) {
                    int startOffset = dataWriter.size();

                    dataWriter.writeString(sig.getThreatName());
                    dataWriter.writeByteArrayWithLength(HexUtils.decodeHex(sig.getFirstBytesHex()));
                    dataWriter.writeByteArrayWithLength(HexUtils.decodeHex(sig.getRemainderHashHex()));
                    dataWriter.writeUInt32(sig.getRemainderLength());
                    dataWriter.writeString(sig.getFileType());
                    dataWriter.writeInt64(sig.getOffsetStart());
                    dataWriter.writeInt64(sig.getOffsetEnd());

                    long length = dataWriter.size() - startOffset;
                    long relativeOffset = startOffset - headerSize;
                    metadataList.add(new EntryMetadata(sig, relativeOffset, length));
                }
                dataBin = dataWriter.toByteArray();
            }

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] dataSha256 = digest.digest(dataBin);

            byte[] manifestBin;
            try (BinaryWriter manifestWriter = new BinaryWriter()) {
                manifestWriter.writeString(manifestMagic);
                manifestWriter.writeUInt16(FORMAT_VERSION);
                manifestWriter.writeUInt8(exportType);
                manifestWriter.writeInt64(Instant.now().toEpochMilli());
                manifestWriter.writeInt64(sinceEpochMillis);
                manifestWriter.writeUInt32(signatures.size());
                manifestWriter.writeRawBytes(dataSha256);

                for (EntryMetadata meta : metadataList) {
                    MalwareSignature sig = meta.signature();
                    manifestWriter.writeUUID(sig.getId());
                    manifestWriter.writeUInt8(sig.getStatus().name().equals("ACTUAL") ? 1 : 2);
                    manifestWriter.writeInt64(sig.getUpdatedAt().toEpochMilli());
                    manifestWriter.writeUInt32(meta.dataOffset());
                    manifestWriter.writeUInt32(meta.dataLength());

                    byte[] sigBytes = Base64.getDecoder().decode(sig.getDigitalSignatureBase64());
                    manifestWriter.writeUInt32(sigBytes.length);
                    manifestWriter.writeRawBytes(sigBytes);
                }

                byte[] unsignedManifestBytes = manifestWriter.toByteArray();
                byte[] manifestSignature = signingService.signRawBytes(unsignedManifestBytes);

                manifestWriter.writeUInt32(manifestSignature.length);
                manifestWriter.writeRawBytes(manifestSignature);

                manifestBin = manifestWriter.toByteArray();
            }

            return new byte[][]{manifestBin, dataBin};

        } catch (Exception e) {
            throw new RuntimeException("Error: Failed to generate binary package", e);
        }
    }
}