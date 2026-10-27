package ikar.android.content;

import java.io.OutputStream;
import java.lang.reflect.Array;

public final class PagedByteBufferOutputStream extends OutputStream {

    protected byte[][] pages = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 1, 256);

    protected int totalBytes = 0;

    protected int currentPageOffset = 0;

    protected int currentPageIndex = 0;

    private void growPages() {
        byte[][] expandedPages = new byte[this.pages.length + 1][];
        System.arraycopy(this.pages, 0, expandedPages, 0, this.pages.length);
        expandedPages[expandedPages.length - 1] = new byte[256];
        this.pages = expandedPages;
    }

    public final int getSize() {
        return this.totalBytes;
    }

    public final byte[] copyBytes(int offset, int length) {
        byte[] chunk = new byte[length];
        int pageOffset = offset % 256;
        int pageIndex = offset / 256;
        int copied = 0;
        while (pageIndex < this.pages.length && copied < length) {
            byte[] page = this.pages[pageIndex];
            int copyLen = length - copied;
            if (copyLen > page.length - pageOffset) {
                copyLen = page.length - pageOffset;
            }
            System.arraycopy(page, pageOffset, chunk, copied, copyLen);
            copied += copyLen;
            pageIndex++;
            pageOffset = 0;
        }
        return chunk;
    }

    @Override
    public final void close() {
        for (int pageIndex = this.pages.length - 1; pageIndex > 0; pageIndex--) {
            this.pages[pageIndex] = null;
        }
        this.pages = null;
        this.totalBytes = 0;
        this.currentPageOffset = 0;
        this.currentPageIndex = 0;
    }

    @Override
    public final void flush() {
    }

    @Override
    public final void write(int value) {
        if (this.currentPageOffset >= 256) {
            this.currentPageIndex++;
            this.currentPageOffset = 0;
            if (this.currentPageIndex >= this.pages.length) {
                growPages();
            }
        }
        this.pages[this.currentPageIndex][this.currentPageOffset] = (byte) (value & 255);
        this.currentPageOffset++;
        this.totalBytes++;
    }

    @Override
    public final void write(byte[] buffer) {
        write(buffer, 0, buffer.length);
    }

    @Override
    public final void write(byte[] buffer, int offset, int length) {
        int remaining = length;
        while (remaining > 0) {
            if (this.currentPageOffset >= 256) {
                this.currentPageIndex++;
                this.currentPageOffset = 0;
                if (this.currentPageIndex >= this.pages.length) {
                    growPages();
                }
            }
            int copyLen = 256 - this.currentPageOffset;
            if (copyLen > remaining) {
                copyLen = remaining;
            }
            System.arraycopy(buffer, offset, this.pages[this.currentPageIndex], this.currentPageOffset, copyLen);
            this.currentPageOffset += copyLen;
            this.totalBytes += copyLen;
            remaining -= copyLen;
            offset += copyLen;
        }
    }
}
