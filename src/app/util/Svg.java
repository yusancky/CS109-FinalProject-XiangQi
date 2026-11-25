/**
 * Copyright 2026 yusancky
 * Copyright 2026 li-ziliu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package app.util;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.girod.javafx.svgimage.SVGImage;
import org.girod.javafx.svgimage.SVGSnapshotParameters;
import org.girod.javafx.svgimage.SVGLoader;

public final class Svg {
    private final String resourcePath;

    public Svg(String resourcePath) {
        if (resourcePath == null) {
            throw new IllegalArgumentException();
        }
        this.resourcePath = resourcePath;
    }

    /**
     * 转换为 JavaFX Image 对象。
     *
     * @param width 转换后图片宽度
     * @param color 填充与描边颜色
     * @param backgroundColor 背景色
     */
    public Image toImage(double width, String color, String backgroundColor) {
        URL url = Svg.class.getResource(resourcePath);
        if (url == null) {
            throw new IllegalArgumentException();
        }
        try (InputStream in = url.openStream()) {
            String svg = new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("currentColor", color);
            String css = "* { -fx-fill: %s; -fx-stroke: %s; }".formatted(color, color);
            SVGImage svgImage = SVGLoader.load(svg, width, css);
            SnapshotParameters snapshotParameters = new SnapshotParameters();
            snapshotParameters.setFill(Color.web(backgroundColor));
            return svgImage.toImage(new SVGSnapshotParameters(snapshotParameters));
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to convert SVG: " + resourcePath, e
            );
        }
    }
}
