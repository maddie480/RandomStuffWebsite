<template>
  <div class="mod-container">
    <div
      v-if="mod.MirroredScreenshots.length >= 2"
      class="bg"
      :style="
        'background: url(\'' +
        mod.MirroredScreenshots[1] +
        '\') center / cover;'
      "
    />
    <div v-if="mod.MirroredScreenshots.length >= 2" class="darken" />

    <div
      class="contents"
      :style="mod.MirroredScreenshots.length >= 2 ? 'margin-top: -290px' : ''"
    >
      <div>
        <a :href="mod.PageURL" rel="noopener" target="_blank" class="gb-link">{{
          mod.Name
        }}</a>
      </div>
      <div class="secondary">{{ mod.Author }}</div>
      <table>
        <tr class="mod-screenshot-and-meta">
          <td>
            <div class="screenshot">
              <img :src="mod.MirroredScreenshots[0]" />
            </div>
          </td>
          <td>
            <div class="secondary metadata">
              {{
                new Date(mod.CreatedDate * 1000).toLocaleDateString(undefined, {
                  hour12: false,
                  year: "numeric",
                  month: "2-digit",
                  day: "2-digit",
                  hour: "2-digit",
                  minute: "2-digit",
                  second: "2-digit",
                })
              }}<br />
              {{ mod.Views }} view{{ mod.Views === 1 ? "" : "s" }} -
              {{ mod.Likes }} like{{ mod.Likes === 1 ? "" : "s" }}<br />
              {{ mod.Downloads }} download{{ mod.Downloads === 1 ? "" : "s" }}
            </div>
          </td>
        </tr>
      </table>
      <div>
        {{ mod.Description }}
      </div>

      <img
        v-if="mod.FeaturedTier > 0"
        class="featured"
        :src="getPictureFor(mod.FeaturedTier)"
        :title="'Featured - Tier ' + mod.FeaturedTier"
      />
      <div class="actions">
        <div
          v-if="mod.ContentWarnings.length > 0"
          :class="
            getContentWarningSeverityStyle(mod.ContentWarnings) + ' for-content'
          "
          :title="getContentWarnings(mod.ContentWarnings, 'Content Warnings:')"
        />
        <div
          v-if="mod.AIWarnings.length > 0"
          src="/img/aiwarning.png"
          :class="getContentWarningSeverityStyle(mod.AIWarnings) + ' for-ai'"
          :title="getContentWarnings(mod.AIWarnings, 'AI was used for:')"
        />
        <button class="btn btn-secondary" @click="openDescription">
          Description
        </button>
        <button class="btn btn-primary" @click="openDownloads">Download</button>
      </div>
    </div>

    <div v-if="descriptionShown" class="modal fade show" tabindex="-1">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ mod.Name }}</h5>
            <button
              type="button"
              class="btn-close"
              aria-label="Close"
              @click="closeDescription"
            ></button>
          </div>
          <div class="modal-body">
            <!-- Let's trust GameBanana on that one... If I'm vulnerable, they are too. -->
            <!-- eslint-disable-next-line vue/no-v-html -->
            <p class="gamebanana-description-html" v-html="mod.Text"></p>
          </div>
        </div>
      </div>
    </div>

    <div v-if="downloadsShown" class="modal fade show" tabindex="-1">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Download {{ mod.Name }}</h5>
            <button
              type="button"
              class="btn-close"
              aria-label="Close"
              @click="closeDownloads"
            ></button>
          </div>
          <div class="modal-body">
            <table
              v-if="getMirroredFiles(mod.Files).length !== 0"
              class="table table-striped"
            >
              <tbody>
                <tr v-for="file in getMirroredFiles(mod.Files)" :key="file.URL">
                  <td class="first">
                    <div>
                      <div>
                        <span class="name-full">{{ file.Name }}</span>
                        <span class="name-truncated">{{
                          file.Name.length > 10
                            ? file.Name.substring(0, 15) + "..."
                            : file.Name
                        }}</span>
                        <span
                          v-if="'EverestYamlId' in file"
                          class="secondary smaller large-only"
                        >
                          ({{ file.EverestYamlId }})</span
                        >
                      </div>
                      <div class="smaller">
                        {{
                          file.Description +
                          (file.Description !== "" ? " - " : "")
                        }}
                        {{
                          file.Size > 1048576
                            ? (file.Size / 1048576).toFixed(2) + " MB"
                            : file.Size > 1024
                              ? (file.Size / 1024).toFixed(2) + " KB"
                              : file.Size + " B"
                        }}
                        <span class="large-only"
                          >-
                          {{
                            new Date(
                              file.CreatedDate * 1000,
                            ).toLocaleDateString(undefined, {
                              hour12: false,
                              year: "numeric",
                              month: "2-digit",
                              day: "2-digit",
                              hour: "2-digit",
                              minute: "2-digit",
                              second: "2-digit",
                            })
                          }}</span
                        >
                      </div>
                    </div>
                  </td>
                  <td v-if="getMirrorLink(file) !== null" class="second">
                    <a
                      class="btn btn-primary"
                      :href="'everest:' + getMirrorLink(file)"
                    >
                      1-click install
                    </a>
                    <a class="btn btn-secondary" :href="getMirrorLink(file)"
                      >Download</a
                    >
                  </td>
                </tr>
              </tbody>
            </table>
            <div v-if="getMirroredFiles(mod.Files).length === 0">
              <div class="not-mirrored text-danger">
                ❌ This mod is not mirrored
              </div>
              <div class="not-mirrored-help">
                Only mods with a valid <code>everest.yaml</code> file are
                available on this mirror.<br />Try downloading it
                <a :href="mod.PageURL" target="_blank"
                  >from GameBanana directly</a
                >
                or switching to another mirror.
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div
      v-if="descriptionShown || downloadsShown"
      class="modal-backdrop fade show"
    />
  </div>
</template>

<script>
export default {
  props: {
    mod: { type: Object, required: true },
    mirror: { type: String, required: true },
  },
  data: () => ({
    descriptionShown: false,
    downloadsShown: false,
  }),
  methods: {
    openDescription() {
      this.descriptionShown = true;
      setTimeout(() => {
        // camouflage the image URLs
        const imgs = document.querySelectorAll(
          ".gamebanana-description-html img",
        );
        for (let i = 0; i < imgs.length; i++) {
          imgs[i].src =
            "https://maddie480.ovh/celeste/mod-browser-camo?" +
            encodeURIComponent(imgs[i].src);
        }
      }, 0);
    },
    closeDescription() {
      this.descriptionShown = false;
    },
    openDownloads() {
      this.downloadsShown = true;
    },
    closeDownloads() {
      this.downloadsShown = false;
    },
    getContentWarningSeverityStyle(warnings) {
      return (
        "content-warning severity-" +
        warnings.map((w) => w.Severity).reduce((a, b) => Math.max(a, b))
      );
    },
    getContentWarnings(warnings, introductoryText) {
      return (
        introductoryText +
        "\n" +
        warnings.map((w) => w.Name).reduce((a, b) => a + "\n" + b)
      );
    },
    getPictureFor(featuredTier) {
      switch (featuredTier) {
        case 1:
          return "/img/firstplace.png";
        case 2:
          return "/img/secondplace.png";
        case 3:
          return "/img/thirdplace.png";
        default:
          return "/img/smallstar.png";
      }
    },
    // Make sure to keep this in sync with
    // - https://github.com/EverestAPI/Olympus/blob/main/sharp/CmdUpdateAllMods.cs :: getAllMirrorUrls
    // - https://github.com/EverestAPI/Everest/blob/dev/Celeste.Mod.mm/Mod/Helpers/ModUpdaterHelper.cs :: getAllMirrorUrls
    getMirrorLink(file) {
      if (this.mirror === "gb") {
        return file.URL;
      }
      if (this.mirror === "wegfan") {
        return `https://celeste.weg.fan/api/v2/download/gamebanana-files/${file.MirrorName}`;
      }
      if (this.mirror === "risingsunlight") {
        return `https://library.risingsunlight.dev/celeste/mods/${file.MirrorName}.zip`;
      }

      if (file.IsLatestVersion) {
        if (this.mirror === "jade") {
          return `https://celestemodupdater.0x0a.de/banana-mirror/${file.MirrorName}.zip`;
        }
        if (this.mirror === "otobot") {
          return `https://banana-mirror-mods.celestemods.com/${file.MirrorName}.zip`;
        }
      }

      return null;
    },
    getMirroredFiles(files) {
      return files.filter((file) => this.getMirrorLink(file) !== null);
    },
  },
};
</script>

<style lang="scss" scoped>
// frame that contains the mod info
.mod-container {
  text-align: left;
  border: solid #aaa 1px;
  border-radius: 5px;
  height: 300px;
  margin: 12px 0 12px 0;

  overflow: hidden;
  position: relative;

  @media (prefers-color-scheme: dark) {
    border: solid #777 1px;
  }
}

// title that links to the GameBanana page
.gb-link {
  color: rgb(33, 37, 41);
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }

  @media (prefers-color-scheme: dark) {
    color: #dedad6;
  }
}

.show {
  display: block;
}

// blurry background
.bg {
  height: 300px;
  width: 100%;

  filter: blur(8px);
  -webkit-filter: blur(8px);

  position: relative;
  z-index: -2;
}

// extra layer to darken / brighten the blurry background
.darken {
  background-color: white;
  opacity: 0.85;
  height: 300px;
  width: 100%;
  margin-top: -300px;

  position: relative;
  z-index: -1;

  @media (prefers-color-scheme: dark) {
    background-color: black;
    opacity: 0.7;
  }
}

// actual contents of the frame
.contents {
  margin: 10px;
}

.screenshot {
  display: inline-block;

  img {
    max-width: 120px;
    max-height: 120px;
    width: auto;
    height: auto;
  }
}

// all "secondary" text that is greyed out a bit
.secondary {
  color: #666;

  @media (prefers-color-scheme: dark) {
    color: #888;
  }
}

// smaller text in italic used in the file list
.smaller {
  font-size: 11pt;
  font-style: italic;

  @media (max-width: 800px) {
    font-size: 10pt;
  }
}

// elements that should only be visible on the largest configuration
@media (max-width: 990px) {
  .large-only {
    display: none;
  }
}

// switch to truncated file names if the device width is < 450px
.name-truncated {
  display: none;
}
@media (max-width: 450px) {
  .name-truncated {
    display: inline;
  }
  .name-full {
    display: none;
  }
}

// date, view count, like count, download count
.metadata {
  display: table-cell;
  height: 120px;
  margin-left: 15px;
  vertical-align: middle;
  padding-left: 10px;
}

// "featured" star positioning
.featured {
  position: absolute;
  bottom: 14px;
  left: 14px;
}

// content warning icon colors
.content-warning {
  width: 32px;
  height: 32px;
  display: inline-block;
  vertical-align: middle;

  &.for-ai {
    mask: url("/img/aiwarning.png");
  }
  &.for-content {
    mask: url("/img/warning.png");
  }

  &.severity-1 {
    background: rgb(102, 179, 230);
  }
  &.severity-2 {
    background: rgb(204, 179, 76);
  }
  &.severity-3 {
    background: rgb(204, 127, 127);
  }
}

// description and download buttons
.actions {
  position: absolute;
  bottom: 15px;
  right: 15px;

  button {
    margin-left: 10px;
  }
}

// custom close button
.close {
  color: black;
  text-decoration: none;
  font-size: 20pt;
  padding: 0 10px;

  @media (prefers-color-scheme: dark) {
    color: white;
  }

  &:hover {
    color: #888;
  }
}

// style for the download dialog: label
.first {
  text-align: left;
  vertical-align: middle;
  font-size: 14pt;
  color: rgb(33, 37, 41);

  @media (max-width: 800px) {
    font-size: 12pt;
  }

  @media (prefers-color-scheme: dark) {
    color: #dedad6;
  }
}

.not-mirrored {
  font-size: 16pt;
  text-align: center;
}
.not-mirrored-help {
  text-align: center;
  margin-top: 10px;
}

// style for the download dialog: buttons column
.second {
  text-align: right;
  vertical-align: middle;

  .btn {
    margin: 2px;
  }
}

// prevent text from overflowing if it is too long
.gamebanana-description-html {
  overflow-wrap: break-word;
}
</style>

<style lang="scss">
// **non-scoped** CSS for GameBanana formatting
// (HTML from GameBanana doesn't have the proper attributes for scoped styles)
.gamebanana-description-html {
  .GreenColor {
    color: #3caa3a;
    @media (prefers-color-scheme: dark) {
      color: #6ee16c;
    }
  }
  .RedColor {
    color: #e62222;
    @media (prefers-color-scheme: dark) {
      color: #ff8585;
    }
  }
  .BlueColor {
    color: #167bc4;
    @media (prefers-color-scheme: dark) {
      color: #77b6e2;
    }
  }
  .OrangeColor {
    color: #fa5412;
    @media (prefers-color-scheme: dark) {
      color: #ff8758;
    }
  }
  .GreyColor {
    color: #747474;
    @media (prefers-color-scheme: dark) {
      color: #b3b3b3;
    }
  }
  .PurpleColor {
    color: #f3357e;
    @media (prefers-color-scheme: dark) {
      color: #fd79ac;
    }
  }
  .Spoiler {
    background: rgba(0, 0, 0, 0.25);
    position: relative;
    cursor: help;
    color: transparent;

    @media (prefers-color-scheme: dark) {
      background: rgba(255, 255, 255, 0.25);
    }

    &:hover {
      background: none;
      color: rgb(44, 62, 80);

      @media (prefers-color-scheme: dark) {
        color: rgb(222, 218, 214);
      }
    }

    & > * {
      visibility: hidden;
    }

    &:hover > * {
      visibility: visible;
    }
  }
}
</style>
